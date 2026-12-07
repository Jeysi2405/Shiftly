package com.example.shiftly.ui.screens.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.R
import com.example.shiftly.data.backup.RestoreMode
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyHairlineDivider
import com.example.shiftly.ui.components.ShiftlyOptionPickerBottomSheet
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.utils.AppUpdateManager
import com.example.shiftly.workers.ShiftlyDailyWorker
import java.io.File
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
    var pendingFileRestoreMode by remember { mutableStateOf(RestoreMode.MERGE) }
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
            viewModel.updateNotificationPreferences(false, false, false, false)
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
            viewModel.restoreBackupBytes(bytes, pendingFileRestoreMode) { result ->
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
                            putExtra(Intent.EXTRA_SUBJECT, "Shiftly Backup JSON")
                            putExtra(Intent.EXTRA_TEXT, backupJson)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Export Shiftly Backup JSON"))
                    }.isSuccess
                    if (!launched) {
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
        onOpenSheet = onOpenSheet,
        onToggleAllNotifications = { enabled ->
            if (enabled) {
                ensureNotificationPermissionThen {
                    viewModel.updateNotificationPreferences(
                        notificationsEnabled = true,
                        billReminderEnabled = true,
                        shiftReminderEnabled = true,
                        savingsReminderEnabled = true
                    )
                    onShowMessage("All notifications turned on")
                }
            } else {
                viewModel.updateNotificationPreferences(
                    notificationsEnabled = false,
                    billReminderEnabled = false,
                    shiftReminderEnabled = false,
                    savingsReminderEnabled = false
                )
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
                onShowMessage("Allow Shiftly to install apps, then tap Install again")
            }
        },
        onExportBackup = triggerJsonShare,
        onExportCsv = { showCsvExportPicker = true },
        onRestoreBackup = {
            pendingFileRestoreMode = RestoreMode.MERGE
            backupFilePicker.launch(BACKUP_PICKER_MIME_TYPES)
        }
    )

    if (showUpdateSheet) {
        AppUpdateBottomSheet(
            state = updateState,
            onDismiss = { showUpdateSheet = false },
            onDownload = { viewModel.startUpdateDownload(context) },
            onCancelDownload = { viewModel.cancelUpdateDownload(context) },
            onInstall = { apkFile ->
                val launched = runCatching {
                    AppUpdateManager.installApk(context, apkFile)
                }.getOrElse { false }
                if (!launched) {
                    onShowMessage("Allow Shiftly to install apps, then tap Install again")
                }
            },
            onRetry = { viewModel.checkForUpdates(installedVersion) }
        )
    }

    if (showCsvExportPicker) {
        ShiftlyOptionPickerBottomSheet(
            title = "Export CSV",
            options = listOf("Shifts CSV", "Expenses CSV"),
            selectedOption = "Shifts CSV",
            optionLabel = { it },
            onSelect = { choice ->
                if (choice == "Shifts CSV") {
                    triggerShiftsCsvShare()
                } else {
                    triggerExpensesCsvShare()
                }
            },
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
                onDismiss = { activeSheet = null },
                onRetry = { viewModel.openViewLog() }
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
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF000000))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 36.sp
                ),
                color = Color(0xFFFFFFFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 6.dp,
                bottom = navBarBottomPadding + 124.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "settings_notifications", contentType = "switch_row") {
                ProfilePitchBlackSwitchRow(
                    iconRes = R.drawable.ic_lucide_bell,
                    iconTint = Color(0xFFFFFFFF),
                    title = "Notifications",
                    checked = state.settings.notificationsEnabled,
                    onCheckedChange = onToggleAllNotifications,
                    outlined = true,
                    onRowClick = { onToggleAllNotifications(!state.settings.notificationsEnabled) }
                )
            }

            item(key = "settings_backup_group", contentType = "grouped_rows") {
                SettingsOutlinedGroupBox {
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_cloud_upload,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Export Backup",
                        inGroup = true,
                        onClick = onExportBackup
                    )
                    ShiftlyHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_file_text,
                        iconTint = Color(0xFFFFFFFF),
                        title = "CSV",
                        inGroup = true,
                        onClick = onExportCsv
                    )
                    ShiftlyHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_rotate_ccw,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Restore Backup",
                        inGroup = true,
                        onClick = onRestoreBackup
                    )
                }
            }

            item(key = "settings_updates_group", contentType = "grouped_rows") {
                SettingsOutlinedGroupBox {
                    SettingsInlineUpdateSection(
                        installedVersion = installedVersion,
                        state = updateState,
                        onCheckUpdates = onCheckUpdates,
                        onOpenUpdateSheet = onOpenUpdateSheet,
                        onDownload = onDownloadUpdate,
                        onCancelDownload = onCancelDownload,
                        onInstall = onInstallUpdate,
                        outlined = false,
                        inGroup = true
                    )
                    ShiftlyHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_file_text,
                        iconTint = Color(0xFFFFFFFF),
                        title = "View Changelog",
                        inGroup = true,
                        onClick = { onOpenSheet(ActiveSettingsSheet.VIEW_LOG) }
                    )
                }
            }

            item(key = "settings_legal_group", contentType = "grouped_rows") {
                SettingsOutlinedGroupBox {
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_info,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Disclaimer",
                        inGroup = true,
                        onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_DISCLAIMER) }
                    )
                    ShiftlyHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_lock,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Privacy",
                        inGroup = true,
                        onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_PRIVACY) }
                    )
                    ShiftlyHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_message_square,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Feedback",
                        inGroup = true,
                        onClick = { onOpenSheet(ActiveSettingsSheet.FEEDBACK) }
                    )
                    ShiftlyHairlineDivider(startInset = 14.dp, endInset = 14.dp)
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_file_text,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Terms and Conditions",
                        inGroup = true,
                        onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_TERMS) }
                    )
                }
            }
        }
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
    val emailSubject = "[Shiftly $feedbackType] $cleanSubject"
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000))
        ) {
            SettingsScreenContent(
                state = ProfileUiState(
                    settings = ShiftlySettingsSnapshot(notificationsEnabled = true)
                ),
                installedVersion = "4.1.4",
                updateState = UpdateState.UpToDate("4.1.4"),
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
