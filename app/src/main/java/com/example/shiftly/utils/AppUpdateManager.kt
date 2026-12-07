package com.example.shiftly.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val changelogBullets: List<String>,
    val downloadUrl: String,
    val sizeBytes: Long
)

data class ReleaseLogEntry(
    val versionName: String,
    val publishedDate: String,
    val changes: List<String>
)

data class DownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long,
    val percent: Int,
    val speedBytesPerSec: Long
)

object AppUpdateManager {

    private const val GITHUB_LATEST_RELEASE_URL =
        "https://api.github.com/repos/Jeysi2405/Shiftly/releases/latest"
    private const val GITHUB_RELEASES_LIST_URL =
        "https://api.github.com/repos/Jeysi2405/Shiftly/releases?per_page=10"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 10_000
    private const val BUFFER_SIZE = 64 * 1024
    private const val PARALLEL_STREAM_COUNT = 4
    private const val UPDATE_APK_FILE_NAME = "Shiftly-update.apk"

    private val DISPLAY_DATE_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

    private val IGNORED_SECTION_HEADERS = setOf(
        "what's changed",
        "whats changed",
        "changelog",
        "changes",
        "release notes",
        "new features",
        "bug fixes",
        "improvements",
        "highlights",
        "summary",
        "updates"
    )

    val LOCAL_FALLBACK_RELEASE_LOG: List<ReleaseLogEntry> = listOf(
        ReleaseLogEntry(
            versionName = "4.0.0",
            publishedDate = "Current Release",
            changes = listOf(
                "Redesigned bottom navigation bar with Home, Tools, Profile, and a quick add button on the right.",
                "Improved Home screen bottom spacing so activity lists and empty states never clip.",
                "Added in-app update checking with fast parallel APK downloads and direct installation.",
                "Added View Log in Profile to read recent release notes inside the app."
            )
        )
    )

    fun getInstalledVersionName(context: Context): String {
        return runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "4.0.0"
    }

    fun getDownloadedApkFile(context: Context): File {
        val updatesDir = File(context.cacheDir, "updates")
        return File(updatesDir, UPDATE_APK_FILE_NAME)
    }

    suspend fun checkLatestRelease(): Result<AppReleaseInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val responseText = fetchGithubJson(GITHUB_LATEST_RELEASE_URL)
            val json = JSONObject(responseText)
            val tagName = json.optString("tag_name", "").trim()
            val versionName = cleanVersionTag(tagName)
            val body = json.optString("body", "").trim()
            val assets = json.optJSONArray("assets")

            var downloadUrl = ""
            var sizeBytes = 0L

            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val assetName = asset.optString("name", "")
                    val assetUrl = asset.optString("browser_download_url", "")
                    if (assetName.endsWith(".apk", ignoreCase = true) ||
                        assetUrl.endsWith(".apk", ignoreCase = true)
                    ) {
                        downloadUrl = assetUrl
                        sizeBytes = asset.optLong("size", 0L)
                        break
                    }
                }
            }

            if (tagName.isBlank() || downloadUrl.isBlank()) {
                throw IOException("No valid APK release found.")
            }

            AppReleaseInfo(
                tagName = tagName,
                versionName = versionName,
                releaseNotes = body,
                changelogBullets = parseReleaseNotes(body),
                downloadUrl = downloadUrl,
                sizeBytes = sizeBytes
            )
        }
    }

    suspend fun fetchReleaseHistory(): Result<List<ReleaseLogEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val responseText = fetchGithubJson(GITHUB_RELEASES_LIST_URL)
            val array = JSONArray(responseText)
            val entries = mutableListOf<ReleaseLogEntry>()

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                if (item.optBoolean("draft", false)) continue

                val tagName = item.optString("tag_name", "").trim()
                val rawName = item.optString("name", "").trim()
                val versionName = cleanVersionTag(tagName.ifBlank { rawName })
                if (versionName.isBlank()) continue

                val publishedRaw = item.optString("published_at", "").trim()
                val publishedDate = formatPublishedDate(publishedRaw)
                val body = item.optString("body", "").trim()
                val bullets = parseReleaseNotes(body)

                entries.add(
                    ReleaseLogEntry(
                        versionName = versionName,
                        publishedDate = publishedDate,
                        changes = bullets
                    )
                )
            }

            entries
        }
    }

    fun parseReleaseNotes(body: String): List<String> {
        if (body.isBlank()) {
            return listOf("General improvements and bug fixes.")
        }

        val bullets = mutableListOf<String>()
        body.lineSequence().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) return@forEach
            if (trimmed.startsWith("```")) return@forEach
            if (trimmed.all { it == '-' || it == '=' || it == '_' || it == '*' }) return@forEach

            val isMarkdownHeader = trimmed.startsWith("#")
            val cleaned = sanitizeReleaseLine(trimmed)
            if (cleaned.isBlank()) return@forEach

            val lower = cleaned.lowercase(Locale.US)
            if (lower.startsWith("full changelog")) return@forEach
            if (lower.startsWith("http://") || lower.startsWith("https://")) return@forEach
            if (isMarkdownHeader && (lower in IGNORED_SECTION_HEADERS || cleaned.length <= 28)) {
                return@forEach
            }
            if (lower in IGNORED_SECTION_HEADERS) return@forEach

            if (cleaned !in bullets) {
                bullets.add(cleaned)
            }
        }

        return bullets.ifEmpty { listOf("General improvements and bug fixes.") }
    }

    private fun sanitizeReleaseLine(rawLine: String): String {
        val withoutMarkdownLinks = rawLine.replace(Regex("\\[([^\\]]+)]\\([^)]+\\)"), "$1")
        val withoutDashes = withoutMarkdownLinks
            .replace(" \u2014 ", ", ")
            .replace(" \u2013 ", ", ")
            .replace("\u2014", ", ")
            .replace("\u2013", "-")

        val noEmojis = StringBuilder(withoutDashes.length)
        var offset = 0
        while (offset < withoutDashes.length) {
            val codePoint = withoutDashes.codePointAt(offset)
            val charCount = Character.charCount(codePoint)
            if (!isEmojiOrSymbol(codePoint)) {
                noEmojis.appendCodePoint(codePoint)
            }
            offset += charCount
        }

        return noEmojis.toString()
            .replace("#", "")
            .replace("**", "")
            .replace("__", "")
            .replace("`", "")
            .replace(Regex("^[\\-*+•>\\s]+"), "")
            .replace(Regex("^\\d+[.)]\\s+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .trimEnd(':')
            .trim()
    }

    private fun isEmojiOrSymbol(codePoint: Int): Boolean {
        if (codePoint == 0x200D || codePoint in 0xFE00..0xFE0F || codePoint in 0x1F000..0x1FFFF) {
            return true
        }
        if (codePoint in 0x2600..0x27BF || codePoint in 0x2300..0x23FF) {
            return true
        }
        val type = Character.getType(codePoint)
        return type == Character.OTHER_SYMBOL.toInt() ||
            type == Character.MODIFIER_SYMBOL.toInt()
    }

    private fun cleanVersionTag(tag: String): String {
        return tag.trim().trimStart('v', 'V').trim()
    }

    private fun formatPublishedDate(isoString: String): String {
        if (isoString.isBlank()) return ""
        return runCatching {
            Instant.parse(isoString)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .format(DISPLAY_DATE_FORMATTER)
        }.getOrElse { "" }
    }

    private fun fetchGithubJson(urlString: String): String {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Shiftly-App")
            }

            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw IOException("Unable to reach update server (HTTP $responseCode).")
            }

            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection?.disconnect()
        }
    }

    fun isUpdateAvailable(currentVersion: String, latestVersion: String): Boolean {
        val currentClean = cleanVersionTag(currentVersion)
        val latestClean = cleanVersionTag(latestVersion)

        val currentParts = currentClean.split(".").mapNotNull { it.toIntOrNull() }
        val latestParts = latestClean.split(".").mapNotNull { it.toIntOrNull() }

        val maxLength = maxOf(currentParts.size, latestParts.size)
        for (i in 0 until maxLength) {
            val curr = currentParts.getOrElse(i) { 0 }
            val lat = latestParts.getOrElse(i) { 0 }
            if (lat > curr) return true
            if (lat < curr) return false
        }
        return false
    }

    fun cleanUpStaleApks(context: Context) {
        val updatesDir = File(context.cacheDir, "updates")
        if (updatesDir.exists()) {
            updatesDir.listFiles()?.forEach { it.delete() }
        }
    }

    private fun resolveFinalUrl(initialUrl: String): String {
        var currentUrl = initialUrl
        var redirectCount = 0
        while (redirectCount < 5) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("User-Agent", "Shiftly-App")
                }
                val code = conn.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val loc = conn.getHeaderField("Location")
                    if (!loc.isNullOrBlank()) {
                        currentUrl = loc
                        redirectCount++
                        continue
                    }
                }
                break
            } finally {
                conn?.disconnect()
            }
        }
        return currentUrl
    }

    fun downloadApk(
        context: Context,
        downloadUrl: String,
        expectedSizeBytes: Long
    ): Flow<DownloadProgress> = flow {
        cleanUpStaleApks(context)
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, UPDATE_APK_FILE_NAME)

        try {
            val finalUrl = resolveFinalUrl(downloadUrl)

            var acceptRanges: String? = null
            var probedContentLength = expectedSizeBytes
            var probeCode = -1

            runCatching {
                var probeConn: HttpURLConnection? = null
                try {
                    probeConn = (URL(finalUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "HEAD"
                        connectTimeout = CONNECT_TIMEOUT_MS
                        readTimeout = READ_TIMEOUT_MS
                        setRequestProperty("User-Agent", "Shiftly-App")
                    }
                    probeCode = probeConn.responseCode
                    acceptRanges = probeConn.getHeaderField("Accept-Ranges")
                    val headerLength = probeConn.getHeaderField("Content-Length")?.toLongOrNull()
                    if (headerLength != null && headerLength > 0L) {
                        probedContentLength = headerLength
                    }
                } finally {
                    probeConn?.disconnect()
                }
            }

            val totalSize = if (probedContentLength > 0L) probedContentLength else expectedSizeBytes
            val supportsRanges = (acceptRanges.equals("bytes", ignoreCase = true) || probeCode == 206) &&
                totalSize > 1_048_576L

            val downloadedBytesCounter = AtomicLong(0L)
            var completedParallel = false

            if (supportsRanges) {
                try {
                    downloadParallelRanges(
                        finalUrl = finalUrl,
                        apkFile = apkFile,
                        totalSize = totalSize,
                        downloadedBytesCounter = downloadedBytesCounter,
                        emitProgress = { emit(it) }
                    )
                    completedParallel = true
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: IOException) {
                    if (apkFile.exists()) apkFile.delete()
                    downloadedBytesCounter.set(0L)
                    completedParallel = false
                }
            }

            if (!completedParallel) {
                downloadSingleStream(
                    finalUrl = finalUrl,
                    apkFile = apkFile,
                    totalSize = totalSize,
                    downloadedBytesCounter = downloadedBytesCounter,
                    emitProgress = { emit(it) }
                )
            }

            val finalDownloaded = apkFile.length()
            if (finalDownloaded <= 0L || (totalSize > 0L && finalDownloaded < totalSize)) {
                apkFile.delete()
                throw IOException("Download incomplete. Please try again.")
            }

            emit(
                DownloadProgress(
                    downloadedBytes = finalDownloaded,
                    totalBytes = if (totalSize > 0L) totalSize else finalDownloaded,
                    percent = 100,
                    speedBytesPerSec = 0L
                )
            )
        } catch (ce: CancellationException) {
            if (apkFile.exists()) apkFile.delete()
            throw ce
        } catch (t: Throwable) {
            if (apkFile.exists()) apkFile.delete()
            throw t
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun downloadParallelRanges(
        finalUrl: String,
        apkFile: File,
        totalSize: Long,
        downloadedBytesCounter: AtomicLong,
        emitProgress: suspend (DownloadProgress) -> Unit
    ) {
        val chunkSize = totalSize / PARALLEL_STREAM_COUNT
        RandomAccessFile(apkFile, "rw").use { it.setLength(totalSize) }

        var lastEmittedTime = System.currentTimeMillis()
        var lastEmittedBytes = 0L

        coroutineScope {
            val chunkJobs = (0 until PARALLEL_STREAM_COUNT).map { index ->
                val startByte = index * chunkSize
                val endByte = if (index == PARALLEL_STREAM_COUNT - 1) {
                    totalSize - 1
                } else {
                    startByte + chunkSize - 1
                }
                async(Dispatchers.IO) {
                    var chunkConn: HttpURLConnection? = null
                    try {
                        chunkConn = (URL(finalUrl).openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = CONNECT_TIMEOUT_MS
                            readTimeout = READ_TIMEOUT_MS
                            setRequestProperty("User-Agent", "Shiftly-App")
                            setRequestProperty("Range", "bytes=$startByte-$endByte")
                        }
                        val chunkCode = chunkConn.responseCode
                        if (chunkCode != 206) {
                            throw IOException("Range request not supported (HTTP $chunkCode).")
                        }

                        chunkConn.inputStream.use { input ->
                            RandomAccessFile(apkFile, "rw").use { raf ->
                                raf.seek(startByte)
                                val buffer = ByteArray(BUFFER_SIZE)
                                var bytesRead: Int
                                while (input.read(buffer).also { bytesRead = it } != -1) {
                                    if (!coroutineContext.isActive) {
                                        throw CancellationException("Download cancelled")
                                    }
                                    raf.write(buffer, 0, bytesRead)
                                    downloadedBytesCounter.addAndGet(bytesRead.toLong())
                                }
                            }
                        }
                    } finally {
                        chunkConn?.disconnect()
                    }
                }
            }

            while (chunkJobs.any { it.isActive }) {
                val currentDownloaded = downloadedBytesCounter.get().coerceAtMost(totalSize)
                val now = System.currentTimeMillis()
                val timeDiff = (now - lastEmittedTime).coerceAtLeast(1L)
                val bytesDiff = (currentDownloaded - lastEmittedBytes).coerceAtLeast(0L)
                val speed = (bytesDiff * 1000L) / timeDiff
                val percent = if (totalSize > 0L) {
                    ((currentDownloaded * 100L) / totalSize).toInt().coerceIn(0, 99)
                } else {
                    0
                }

                emitProgress(
                    DownloadProgress(
                        downloadedBytes = currentDownloaded,
                        totalBytes = totalSize,
                        percent = percent,
                        speedBytesPerSec = speed
                    )
                )

                lastEmittedTime = now
                lastEmittedBytes = currentDownloaded
                delay(200)
            }

            chunkJobs.awaitAll()
        }
    }

    private suspend fun downloadSingleStream(
        finalUrl: String,
        apkFile: File,
        totalSize: Long,
        downloadedBytesCounter: AtomicLong,
        emitProgress: suspend (DownloadProgress) -> Unit
    ) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(finalUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "Shiftly-App")
            }
            if (conn.responseCode !in 200..299) {
                throw IOException("Download failed (HTTP ${conn.responseCode}).")
            }

            val resolvedTotal = conn.contentLengthLong.takeIf { it > 0L } ?: totalSize
            var lastEmittedTime = System.currentTimeMillis()
            var lastEmittedBytes = 0L

            conn.inputStream.use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        if (!coroutineContext.isActive) {
                            throw CancellationException("Download cancelled")
                        }
                        output.write(buffer, 0, bytesRead)
                        val currentDownloaded = downloadedBytesCounter.addAndGet(bytesRead.toLong())
                            .let { if (resolvedTotal > 0L) it.coerceAtMost(resolvedTotal) else it }

                        val now = System.currentTimeMillis()
                        if (now - lastEmittedTime >= 200L) {
                            val timeDiff = (now - lastEmittedTime).coerceAtLeast(1L)
                            val bytesDiff = (currentDownloaded - lastEmittedBytes).coerceAtLeast(0L)
                            val speed = (bytesDiff * 1000L) / timeDiff
                            val percent = if (resolvedTotal > 0L) {
                                ((currentDownloaded * 100L) / resolvedTotal).toInt().coerceIn(0, 99)
                            } else {
                                0
                            }

                            emitProgress(
                                DownloadProgress(
                                    downloadedBytes = currentDownloaded,
                                    totalBytes = resolvedTotal,
                                    percent = percent,
                                    speedBytesPerSec = speed
                                )
                            )
                            lastEmittedTime = now
                            lastEmittedBytes = currentDownloaded
                        }
                    }
                    output.flush()
                }
            }
        } finally {
            conn?.disconnect()
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openUnknownAppSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun installApk(context: Context, apkFile: File): Boolean {
        if (!canRequestPackageInstalls(context)) {
            openUnknownAppSourcesSettings(context)
            return false
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }
}
