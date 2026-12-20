package com.example.shiftly.ui.screens.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyOptionPickerBottomSheet
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.TikTokSansFontFamily
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.AppUpdateManager
import com.example.shiftly.workers.ShiftlyDailyWorker
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val DEVELOPER_FEEDBACK_EMAIL = "jameschristian.huelar24@gmail.com"
private val BACKUP_PICKER_MIME_TYPES = arrayOf("application/zip", "application/json", "text/plain", "*/*")

private enum class ActiveSettingsSheet {
    FEEDBACK,
    LEGAL_TERMS,
    LEGAL_PRIVACY,
    LEGAL_DISCLAIMER,
    VIEW_LOG
}

@Composable
fun ProfileScreen(
    repository: ShiftlyRepository,
    onBack: (() -> Unit)? = null,
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val viewLogState by viewModel.viewLogState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val installedVersion = remember(context) {
        AppUpdateManager.getInstalledVersionName(context)
    }
    val scope = rememberCoroutineScope()
    var activeSheet by remember { mutableStateOf<ActiveSettingsSheet?>(null) }
    var showUpdateSheet by remember { mutableStateOf(false) }
    var lastAutoShownUpdateVersion by remember { mutableStateOf<String?>(null) }
    var showCsvExportPicker by remember { mutableStateOf(false) }
    var showRestoreConfirmSheet by remember { mutableStateOf(false) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    LaunchedEffect(installedVersion) {
        if (updateState is UpdateState.Idle) {
            viewModel.checkForUpdates(installedVersion)
        }
    }

    LaunchedEffect(updateState) {
        val available = updateState as? UpdateState.Available ?: return@LaunchedEffect
        if (lastAutoShownUpdateVersion != available.latestVersion) {
            lastAutoShownUpdateVersion = available.latestVersion
            showUpdateSheet = true
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingNotificationAction
        pendingNotificationAction = null
        if (granted) {
            action?.invoke()
            scope.launch(Dispatchers.IO) {
                ShiftlyDailyWorker.triggerImmediateCheck(context)
            }
        } else {
            viewModel.setNotificationsEnabled(false)
            onShowMessage("Notification permission denied. Enable in Android Settings.")
        }
    }

    fun ensureNotificationPermissionThen(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            onGranted()
            scope.launch(Dispatchers.IO) {
                ShiftlyDailyWorker.triggerImmediateCheck(context)
            }
        } else {
            pendingNotificationAction = onGranted
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val backupFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
            }
            if (bytes == null) {
                onShowMessage("Could not read selected backup file")
                return@launch
            }
            viewModel.restoreBackupBytes(bytes) { result ->
                activeSheet = null
                result.fold(
                    onSuccess = { msg -> onShowMessage(msg) },
                    onFailure = { err -> onShowMessage("Restore failed: ${err.message ?: "invalid backup"}") }
                )
            }
        }
    }

    val triggerJsonShare: () -> Unit = {
        viewModel.exportBackup { result ->
            result.fold(
                onSuccess = { backupJson ->
                    val launched = runCatching {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Shifty Backup JSON")
                            putExtra(Intent.EXTRA_TEXT, backupJson)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Export Shifty Backup JSON"))
                    }.isSuccess
                    if (launched) {
                        onShowMessage("Backup exported")
                    } else {
                        onShowMessage("No app available to share this backup")
                    }
                },
                onFailure = { err ->
                    onShowMessage("Export failed: ${err.message ?: "storage error"}")
                }
            )
        }
    }

    val triggerShiftsCsvShare: () -> Unit = {
        viewModel.exportShiftsCsv { result ->
            result.fold(
                onSuccess = { csvFile ->
                    val launched = shareExportFile(
                        context = context,
                        file = csvFile,
                        mimeType = "text/csv",
                        chooserTitle = "Export Shifts (CSV)"
                    )
                    onShowMessage(
                        if (launched) "Shifts CSV ready to share"
                        else "No app available to share this file"
                    )
                },
                onFailure = { err ->
                    onShowMessage("Export failed: ${err.message ?: "storage error"}")
                }
            )
        }
    }

    val triggerExpensesCsvShare: () -> Unit = {
        viewModel.exportExpensesCsv { result ->
            result.fold(
                onSuccess = { csvFile ->
                    val launched = shareExportFile(
                        context = context,
                        file = csvFile,
                        mimeType = "text/csv",
                        chooserTitle = "Export Expenses (CSV)"
                    )
                    onShowMessage(
                        if (launched) "Expenses CSV ready to share"
                        else "No app available to share this file"
                    )
                },
                onFailure = { err ->
                    onShowMessage("Export failed: ${err.message ?: "storage error"}")
                }
            )
        }
    }

    val onOpenSheet = remember {
        { sheet: ActiveSettingsSheet ->
            if (sheet == ActiveSettingsSheet.VIEW_LOG) {
                viewModel.openViewLog()
            }
            activeSheet = sheet
        }
    }

    SettingsScreenContent(
        state = state,
        installedVersion = installedVersion,
        updateState = updateState,
        onBack = onBack,
        onOpenSheet = onOpenSheet,
        onSelectThemeMode = { mode ->
            viewModel.setThemeMode(mode)
        },
        onToggleAllNotifications = { enabled ->
            if (enabled) {
                ensureNotificationPermissionThen {
                    viewModel.setNotificationsEnabled(true)
                    onShowMessage("All notifications turned on")
                }
            } else {
                viewModel.setNotificationsEnabled(false)
                onShowMessage("All notifications turned off")
            }
        },
        onCheckUpdates = {
            lastAutoShownUpdateVersion = null
            viewModel.checkForUpdates(installedVersion)
        },
        onOpenUpdateSheet = { showUpdateSheet = true },
        onDownloadUpdate = {
            showUpdateSheet = true
            viewModel.startUpdateDownload(context)
        },
        onCancelDownload = { viewModel.cancelUpdateDownload(context) },
        onInstallUpdate = { apkFile ->
            val launched = runCatching {
                AppUpdateManager.installApk(context, apkFile)
            }.getOrElse { false }
            if (!launched) {
                onShowMessage("Allow Shifty to install apps, then tap Install again")
            }
        },
        onExportBackup = triggerJsonShare,
        onExportCsv = { showCsvExportPicker = true },
        onRestoreBackup = { showRestoreConfirmSheet = true }
    )

    if (showRestoreConfirmSheet) {
        RestoreBackupConfirmSheet(
            onConfirm = {
                showRestoreConfirmSheet = false
                backupFilePicker.launch(BACKUP_PICKER_MIME_TYPES)
            },
            onDismiss = { showRestoreConfirmSheet = false }
        )
    }

    if (showUpdateSheet) {
        AppUpdateBottomSheet(
            state = updateState,
            onDismiss = {
                showUpdateSheet = false
                viewModel.dismissUpdateSheet(context)
            },
            onDownload = { viewModel.startUpdateDownload(context) },
            onCancelDownload = { viewModel.cancelUpdateDownload(context) },
            onInstall = { apkFile ->
                val launched = runCatching {
                    AppUpdateManager.installApk(context, apkFile)
                }.getOrElse { false }
                if (!launched) {
                    onShowMessage("Allow Shifty to install apps, then tap Install again")
                }
            },
            onRetry = { viewModel.checkForUpdates(installedVersion) }
        )
    }

    if (showCsvExportPicker) {
        ExportCsvBottomSheet(
            onExportShifts = triggerShiftsCsvShare,
            onExportExpenses = triggerExpensesCsvShare,
            onDismiss = { showCsvExportPicker = false }
        )
    }

    when (activeSheet) {
        ActiveSettingsSheet.FEEDBACK -> {
            FeedbackBottomSheet(
                defaultName = "",
                onDismiss = { activeSheet = null },
                onSendFeedback = { feedbackType, subject, senderName, details, includeDeviceInfo ->
                    val launched = launchFeedbackEmail(
                        context = context,
                        feedbackType = feedbackType,
                        subject = subject,
                        senderName = senderName,
                        details = details,
                        includeDeviceInfo = includeDeviceInfo
                    )
                    activeSheet = null
                    if (!launched) {
                        onShowMessage("No email app installed on this device")
                    }
                }
            )
        }

        ActiveSettingsSheet.LEGAL_TERMS -> {
            LegalInfoBottomSheet(
                topic = LegalTopic.TERMS,
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.LEGAL_PRIVACY -> {
            LegalInfoBottomSheet(
                topic = LegalTopic.PRIVACY,
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.LEGAL_DISCLAIMER -> {
            LegalInfoBottomSheet(
                topic = LegalTopic.DISCLAIMER,
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.VIEW_LOG -> {
            ViewLogBottomSheet(
                state = viewLogState,
                onDismiss = { activeSheet = null }
            )
        }

        null -> Unit
    }
}

@Composable
private fun SettingsScreenContent(
    state: ProfileUiState,
    installedVersion: String,
    updateState: UpdateState,
    onOpenSheet: (ActiveSettingsSheet) -> Unit,
    onBack: (() -> Unit)? = null,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    onToggleAllNotifications: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateSheet: () -> Unit = {},
    onDownloadUpdate: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallUpdate: (File) -> Unit,
    onExportBackup: () -> Unit = {},
    onExportCsv: () -> Unit = {},
    onRestoreBackup: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val lastBackupLabel = remember(state.lastBackupMillis, locale) {
        if (state.lastBackupMillis > 0L) {
            val formatted = Instant.ofEpochMilli(state.lastBackupMillis)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
            "Last backup: $formatted"
        } else {
            null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Settings header with 48.dp back arrow
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(
                        start = if (onBack != null) 4.dp else 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onBack()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = TikTokSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        lineHeight = 34.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = navBarBottomPadding + 148.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Grouped Preferences (Appearance + Notifications)
                    item(key = "settings_preferences_group", contentType = "grouped_rows") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SettingsOutlinedGroupBox {
                                SettingsAppearanceCard(
                                    selectedMode = state.themeMode,
                                    onSelectMode = onSelectThemeMode
                                )
                                ProfilePitchBlackSwitchRow(
                                    icon = Icons.Outlined.Notifications,
                                    title = "Notifications",
                                    checked = state.notificationsEnabled,
                                    onCheckedChange = onToggleAllNotifications,
                                    onRowClick = { onToggleAllNotifications(!state.notificationsEnabled) }
                                )
                            }
                        }
                    }

                    item(key = "settings_backup_group", contentType = "grouped_rows") {
                        Column {
                            Text(
                                text = "Data",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textMuted,
                                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                            )
                            SettingsOutlinedGroupBox {
                                ProfilePitchBlackRow(
                                    icon = Icons.Outlined.CloudUpload,
                                    title = "Export backup",
                                    subtitle = lastBackupLabel,
                                    onClick = onExportBackup
                                )
                                ProfilePitchBlackRow(
                                    icon = Icons.Outlined.TableChart,
                                    title = "Export CSV",
                                    onClick = onExportCsv
                                )
                                ProfilePitchBlackRow(
                                    icon = Icons.Outlined.Download,
                                    title = "Restore backup",
                                    onClick = onRestoreBackup
                                )
                            }
                        }
                    }

                    item(key = "settings_updates_group", contentType = "grouped_rows") {
                        Column {
                            Text(
                                text = "App",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textMuted,
                                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                            )
                            SettingsOutlinedGroupBox {
                                SettingsInlineUpdateSection(
                                    installedVersion = installedVersion,
                                    state = updateState,
                                    onCheckUpdates = onCheckUpdates,
                                    onOpenUpdateSheet = onOpenUpdateSheet,
                                    onDownload = onDownloadUpdate,
                                    onCancelDownload = onCancelDownload,
                                    onInstall = onInstallUpdate
                                )
                                ProfilePitchBlackRow(
                                    icon = Icons.Outlined.AutoAwesome,
                                    title = "View changelog",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.VIEW_LOG) }
                                )
                                ProfilePitchBlackRow(
                                    icon = Icons.Outlined.ChatBubbleOutline,
                                    title = "Feedback",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.FEEDBACK) }
                                )
                            }
                        }
                    }

                    item(key = "settings_legal_group", contentType = "grouped_rows") {
                        Column {
                            Text(
                                text = "Legal",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textMuted,
                                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                            )
                            SettingsOutlinedGroupBox {
                                ProfilePitchBlackRow(
                                    icon = Icons.Outlined.Info,
                                    title = "Disclaimer",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_DISCLAIMER) }
                                )
                                ProfilePitchBlackRow(
                                    icon = Icons.Outlined.Lock,
                                    title = "Privacy",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_PRIVACY) }
                                )
                                ProfilePitchBlackRow(
                                    icon = Icons.Outlined.Description,
                                    title = "Terms and conditions",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_TERMS) }
                                )
                            }
                        }
                    }

                    // Minimal centered footer below Legal
                    item(key = "settings_footer", contentType = "footer") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Shifty",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textMuted,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Version $installedVersion",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TikTokSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ).tabular(),
                                color = colors.textMuted.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Smooth solid-to-clear black fade directly below the sticky header (only visible when scrolled)
                val showTopFade by remember(listState) {
                    derivedStateOf { listState.canScrollBackward }
                }
                val topFadeAlpha by animateFloatAsState(
                    targetValue = if (showTopFade) 1f else 0f,
                    animationSpec = tween(durationMillis = 160),
                    label = "settingsTopFadeAlpha"
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(22.dp)
                        .graphicsLayer { alpha = topFadeAlpha }
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(colors.background, Color.Transparent)
                            )
                        )
                )
            }
        }

        // Stronger clear-to-black fade behind the floating bottom bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(navBarBottomPadding + 132.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            colors.background.copy(alpha = 0.85f),
                            colors.background
                        )
                    )
                )
        )
    }
}

private fun launchFeedbackEmail(
    context: Context,
    feedbackType: String,
    subject: String,
    senderName: String,
    details: String,
    includeDeviceInfo: Boolean
): Boolean {
    val cleanSubject = subject.trim().ifBlank { feedbackType }
    val emailSubject = "[Shifty $feedbackType] $cleanSubject"
    val emailBody = buildString {
        append(details.trim())
        if (senderName.isNotBlank()) {
            append("\n\nFrom: ")
            append(senderName.trim())
        }
        if (includeDeviceInfo) {
            val appVersion = AppUpdateManager.getInstalledVersionName(context)
            val deviceModel = listOf(Build.MANUFACTURER, Build.MODEL)
                .filter { it.isNotBlank() }
                .joinToString(" ")
            append("\n\n---\n")
            append("App Version: $appVersion\n")
            append("Android OS: Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
            append("Device: $deviceModel")
        }
    }

    val mailtoIntent = Intent(Intent.ACTION_SENDTO, "mailto:$DEVELOPER_FEEDBACK_EMAIL".toUri()).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(DEVELOPER_FEEDBACK_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, emailSubject)
        putExtra(Intent.EXTRA_TEXT, emailBody)
    }

    return runCatching {
        context.startActivity(mailtoIntent)
    }.recoverCatching {
        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(DEVELOPER_FEEDBACK_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, emailSubject)
            putExtra(Intent.EXTRA_TEXT, emailBody)
        }
        context.startActivity(Intent.createChooser(fallbackIntent, "Send Feedback"))
    }.isSuccess
}

private fun shareExportFile(
    context: Context,
    file: File,
    mimeType: String,
    chooserTitle: String
): Boolean {
    return runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }.isSuccess
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Settings Monochrome OLED")
@Composable
private fun SettingsScreenPreview() {
    ShiftlyTheme {
        val colors = ShiftlyColors.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            SettingsScreenContent(
                state = ProfileUiState(notificationsEnabled = true),
                installedVersion = "4.5.5",
                updateState = UpdateState.UpToDate("4.5.5"),
                onBack = {},
                onOpenSheet = {},
                onToggleAllNotifications = {},
                onCheckUpdates = {},
                onDownloadUpdate = {},
                onCancelDownload = {},
                onInstallUpdate = {}
            )
            FloatingPillBottomBar(
                items = Screen.bottomNavItems,
                isSelected = { it == Screen.Profile },
                onSelect = {},
                onFabClick = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
