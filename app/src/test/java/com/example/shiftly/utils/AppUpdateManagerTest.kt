package com.example.shiftly.utils

import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun isUpdateAvailable_comparesSemanticVersionsCorrectly() {
        assertTrue(AppUpdateManager.isUpdateAvailable("4.7.16", "4.7.17"))
        assertTrue(AppUpdateManager.isUpdateAvailable("4.7.17", "v4.7.18"))
        assertTrue(AppUpdateManager.isUpdateAvailable("4.7.9", "4.7.10"))
        assertFalse(AppUpdateManager.isUpdateAvailable("4.7.17", "v4.7.17"))
        assertFalse(AppUpdateManager.isUpdateAvailable("4.7.18", "4.7.17"))
    }

    @Test
    fun defaultApkDownloadUrl_usesCurrentShiftyReleaseFilename() {
        assertEquals(
            "https://github.com/Jeysi2405/Shiftly/releases/download/v4.7.18/Shifty.4.7.18-release.apk",
            AppUpdateManager.defaultApkDownloadUrl("v4.7.18")
        )
    }

    @Test
    fun extractApkUrlFromExpandedAssetsHtml_resolvesRelativeAndAbsoluteHref() {
        val relativeHtml = """
            <a href="/Jeysi2405/Shiftly/releases/download/v4.7.17/Shifty.4.7.17-release.apk">APK</a>
        """.trimIndent()
        assertEquals(
            "https://github.com/Jeysi2405/Shiftly/releases/download/v4.7.17/Shifty.4.7.17-release.apk",
            AppUpdateManager.extractApkUrlFromExpandedAssetsHtml(relativeHtml)
        )

        val absoluteHtml = """
            <a href="https://github.com/Jeysi2405/Shiftly/releases/download/v4.7.18/Shifty.4.7.18-release.apk">APK</a>
        """.trimIndent()
        assertEquals(
            "https://github.com/Jeysi2405/Shiftly/releases/download/v4.7.18/Shifty.4.7.18-release.apk",
            AppUpdateManager.extractApkUrlFromExpandedAssetsHtml(absoluteHtml)
        )

        assertNull(AppUpdateManager.extractApkUrlFromExpandedAssetsHtml("<a href=\"/foo/bar.zip\">ZIP</a>"))
    }

    @Test
    fun formatUpdateErrorMessage_returnsClearPlainLanguageReasons() {
        assertEquals(
            "No internet connection",
            AppUpdateManager.formatUpdateErrorMessage(UnknownHostException("github.com"))
        )
        assertEquals(
            "Connection timed out",
            AppUpdateManager.formatUpdateErrorMessage(SocketTimeoutException("timeout"))
        )
        assertEquals(
            "Secure connection failed",
            AppUpdateManager.formatUpdateErrorMessage(SSLHandshakeException("handshake"))
        )
    }
}
