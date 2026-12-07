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
import com.example.shiftly.data.local.CategoryBudgetSetting
import com.example.shiftly.data.local.ManagedCategorySetting
import com.example.shiftly.data.local.RecurringEntrySetting
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyFeatureGuideSheet
import com.example.shiftly.ui.components.ShiftlyOptionPickerBottomSheet
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.screens.lock.LocalSuppressNextRelock
import com.example.shiftly.ui.screens.lock.canUseBiometrics
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.utils.AppUpdateManager
import com.example.shiftly.utils.ShiftlyFormatters
import com.example.shiftly.workers.ShiftlyDailyWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val DEVELOPER_FEEDBACK_EMAIL = "jameschristian.huelar24@gmail.com"
private val BACKUP_PICKER_MIME_TYPES = arrayOf("application/zip", "application/json", "text/plain", "*/*")

private enum class ActiveSettingsSheet {
    ACCOUNT,
    CURRENCY,
    NOTIFICATIONS,
    BUDGETS,
    APP_LOCK,
    BACKUP_EXPORT,
    FEATURE_GUIDE,
    FEEDBACK,
    LEGAL_TERMS,
    LEGAL_PRIVACY,
    LEGAL_DISCLAIMER,
    CHECK_UPDATES,
    VIEW_LOG
}

@Composable
fun ProfileScreen(
    repository: ShiftlyRepository,
    onShowMessage: (String) -> Unit = {},
    onReplayTutorial: () -> Unit = {}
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
    val suppressNextRelock = LocalSuppressNextRelock.current
    var activeSheet by remember { mutableStateOf<ActiveSettingsSheet?>(null) }
    var showCsvExportPicker by remember { mutableStateOf(false) }
    var pendingFileRestoreMode by remember { mutableStateOf(RestoreMode.MERGE) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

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
            viewModel.updateNotificationsEnabled(false)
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
            suppressNextRelock()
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
                    suppressNextRelock()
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
                    suppressNextRelock()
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
                    suppressNextRelock()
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

    val onOpenSheet = remember(installedVersion) {
        { sheet: ActiveSettingsSheet ->
            when (sheet) {
                ActiveSettingsSheet.CHECK_UPDATES -> viewModel.checkForUpdates(installedVersion)
                ActiveSettingsSheet.VIEW_LOG -> viewModel.openViewLog()
                else -> Unit
            }
            activeSheet = sheet
        }
    }

    ProfileScreenContent(
        state = state,
        onOpenSheet = onOpenSheet,
        onSaveWorkRateAndCurrency = { newCurrency, newHourlyRate ->
            if (newCurrency != state.currencySymbol) {
                viewModel.changeCurrency(newCurrency, null)
            }
            viewModel.updateProfileDetails(
                userName = state.userName,
                jobTitle = state.jobTitle,
                workplace = state.workplace,
                workType = state.workType,
                targetWeeklyHours = state.targetWeeklyHours,
                defaultHourlyRate = newHourlyRate
            )
            onShowMessage("Shift rate and currency saved")
        },
        onToggleNotifications = { enabled ->
            if (enabled) {
                ensureNotificationPermissionThen {
                    viewModel.updateNotificationsEnabled(true)
                    onShowMessage("Notifications enabled")
                }
            } else {
                viewModel.updateNotificationsEnabled(false)
                onShowMessage("Notifications paused")
            }
        },
        onToggleAppLock = { enabled ->
            val method = state.settings.appLockMethod
            val timeoutSeconds = state.settings.appLockTimeoutSeconds
            val needsPinSetup = enabled && method != "Fingerprint Only" && !state.settings.hasAppLockPin
            val needsBiometricReview = enabled && method == "Fingerprint Only" && !canUseBiometrics(context)
            when {
                !enabled && state.settings.appLockEnabled -> {
                    activeSheet = ActiveSettingsSheet.APP_LOCK
                    onShowMessage("Verify your identity to turn off App Lock")
                }
                needsPinSetup || needsBiometricReview -> {
                    activeSheet = ActiveSettingsSheet.APP_LOCK
                    onShowMessage(
                        if (needsPinSetup) "Set a 4-digit PIN to enable App Lock"
                        else "Review lock method. No biometrics detected."
                    )
                }
                else -> {
                    viewModel.updateAppLock(
                        enabled = enabled,
                        method = method,
                        newPin = null,
                        timeoutSeconds = timeoutSeconds
                    )
                    onShowMessage(if (enabled) "App lock active ($method)" else "App lock turned off")
                }
            }
        },
        onExportBackup = triggerJsonShare,
        onExportCsv = { showCsvExportPicker = true },
        onRestoreBackup = {
            pendingFileRestoreMode = RestoreMode.MERGE
            suppressNextRelock()
            backupFilePicker.launch(BACKUP_PICKER_MIME_TYPES)
        },
        onReplayTutorial = onReplayTutorial
    )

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

    val sheetActionState = remember(activeSheet) { ShiftlySheetActionState() }

    when (activeSheet) {
        ActiveSettingsSheet.ACCOUNT -> {
            SettingsSheetContainer(
                title = "Account Profile",
                onDismiss = { activeSheet = null },
                actionLabel = "Save",
                actionEnabled = sheetActionState.enabled,
                onAction = { sheetActionState.onSave?.invoke() }
            ) {
                AccountEditSheetContent(
                    currentName = state.userName,
                    jobTitle = state.jobTitle,
                    workplace = state.workplace,
                    workType = state.workType,
                    targetWeeklyHours = state.targetWeeklyHours,
                    currencySymbol = state.currencySymbol,
                    currentHourlyRate = state.defaultHourlyRate,
                    onSave = { newName, newJobTitle, newWorkplace, newWorkType, newTargetHours, newHourlyRate ->
                        viewModel.updateProfileDetails(
                            userName = newName,
                            jobTitle = newJobTitle,
                            workplace = newWorkplace,
                            workType = newWorkType,
                            targetWeeklyHours = newTargetHours,
                            defaultHourlyRate = newHourlyRate
                        )
                        activeSheet = null
                        onShowMessage("Profile updated")
                    },
                    onDismiss = { activeSheet = null },
                    actionState = sheetActionState
                )
            }
        }

        ActiveSettingsSheet.CURRENCY -> {
            SettingsSheetContainer(
                title = "Currency",
                onDismiss = { activeSheet = null }
            ) {
                CurrencyPickerSheetContent(
                    currentCurrency = state.currencySymbol,
                    onApplyCurrency = { symbol, conversionRate ->
                        viewModel.changeCurrency(symbol, conversionRate)
                        activeSheet = null
                        onShowMessage(
                            if (conversionRate != null) "Converted amounts to $symbol"
                            else "Currency changed to $symbol"
                        )
                    },
                    onDismiss = { activeSheet = null }
                )
            }
        }

        ActiveSettingsSheet.NOTIFICATIONS -> {
            SettingsSheetContainer(
                title = "Notifications",
                onDismiss = { activeSheet = null },
                actionLabel = "Save",
                actionEnabled = sheetActionState.enabled,
                onAction = { sheetActionState.onSave?.invoke() }
            ) {
                NotificationsSheetContent(
                    notificationsEnabled = state.settings.notificationsEnabled,
                    billReminderEnabled = state.settings.billReminderEnabled,
                    shiftReminderEnabled = state.settings.shiftReminderEnabled,
                    savingsReminderEnabled = state.settings.savingsReminderEnabled,
                    onSave = { enabled, bills, shifts, savings ->
                        if (enabled && (bills || shifts || savings)) {
                            ensureNotificationPermissionThen {
                                viewModel.updateNotificationPreferences(enabled, bills, shifts, savings)
                                activeSheet = null
                                onShowMessage("Notification preferences saved")
                            }
                        } else {
                            viewModel.updateNotificationPreferences(enabled, bills, shifts, savings)
                            activeSheet = null
                            onShowMessage("Notification preferences saved")
                        }
                    },
                    onDismiss = { activeSheet = null },
                    actionState = sheetActionState
                )
            }
        }

        ActiveSettingsSheet.BUDGETS -> {
            SettingsSheetContainer(
                title = "Budgets",
                onDismiss = { activeSheet = null },
                actionLabel = "Save",
                actionEnabled = sheetActionState.enabled,
                onAction = { sheetActionState.onSave?.invoke() }
            ) {
                BudgetsEditorSheetContent(
                    currencySymbol = state.currencySymbol,
                    currentMonthlyBudget = state.monthlyBudget,
                    currentCategoryBudgets = state.settings.categoryBudgets,
                    managedCategories = state.settings.managedCategories,
                    onDismiss = { activeSheet = null },
                    onSave = { monthly, categoryList, managedList ->
                        viewModel.updateBudgets(monthly, categoryList)
                        viewModel.updateManagedCategories(managedList)
                        activeSheet = null
                        onShowMessage("Budgets saved")
                    },
                    actionState = sheetActionState
                )
            }
        }

        ActiveSettingsSheet.APP_LOCK -> {
            SettingsSheetContainer(
                title = "App Lock Security",
                onDismiss = { activeSheet = null },
                actionLabel = "Save",
                actionEnabled = sheetActionState.enabled,
                onAction = { sheetActionState.onSave?.invoke() }
            ) {
                AppLockSheetContent(
                    currentEnabled = state.settings.appLockEnabled,
                    currentMethod = state.settings.appLockMethod,
                    hasSavedPin = state.settings.hasAppLockPin,
                    currentPinHash = state.settings.appLockPinHash,
                    currentTimeoutSeconds = state.settings.appLockTimeoutSeconds,
                    onSave = { enabled, method, newPin, timeoutSeconds ->
                        viewModel.updateAppLock(enabled, method, newPin, timeoutSeconds)
                        activeSheet = null
                        onShowMessage(
                            if (enabled) {
                                "App lock saved (${method.replace(" Only", "")} · ${formatAppLockTimeoutLabel(timeoutSeconds)})"
                            } else {
                                "App lock disabled"
                            }
                        )
                    },
                    onDismiss = { activeSheet = null },
                    actionState = sheetActionState
                )
            }
        }

        ActiveSettingsSheet.BACKUP_EXPORT -> {
            SettingsSheetContainer(
                title = "Backup & Export",
                onDismiss = { activeSheet = null }
            ) {
                BackupAndExportSheetContent(
                    onExportJson = {
                        activeSheet = null
                        triggerJsonShare()
                    },
                    onRestoreBackup = {
                        pendingFileRestoreMode = RestoreMode.MERGE
                        suppressNextRelock()
                        backupFilePicker.launch(BACKUP_PICKER_MIME_TYPES)
                    },
                    onExportShiftsCsv = {
                        activeSheet = null
                        triggerShiftsCsvShare()
                    },
                    onExportExpensesCsv = {
                        activeSheet = null
                        triggerExpensesCsvShare()
                    },
                    onDismiss = { activeSheet = null }
                )
            }
        }

        ActiveSettingsSheet.FEATURE_GUIDE -> {
            ShiftlyFeatureGuideSheet(
                primaryButtonText = "Close",
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.FEEDBACK -> {
            FeedbackBottomSheet(
                defaultName = state.userName,
                onDismiss = { activeSheet = null },
                onSendFeedback = { feedbackType, subject, senderName, details, includeDeviceInfo ->
                    suppressNextRelock()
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

        ActiveSettingsSheet.CHECK_UPDATES -> {
            AppUpdateBottomSheet(
                state = updateState,
                onDismiss = {
                    viewModel.dismissUpdateSheet(context)
                    activeSheet = null
                },
                onDownload = { viewModel.startUpdateDownload(context) },
                onCancelDownload = { viewModel.cancelUpdateDownload(context) },
                onInstall = { apkFile ->
                    suppressNextRelock()
                    val launched = runCatching {
                        AppUpdateManager.installApk(context, apkFile)
                    }.getOrElse { false }
                    if (!launched) {
                        onShowMessage("Allow Shiftly to install apps, then tap Install Update again")
                    }
                },
                onRetry = { viewModel.checkForUpdates(installedVersion) }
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
private fun ProfileScreenContent(
    state: ProfileUiState,
    onOpenSheet: (ActiveSettingsSheet) -> Unit,
    onSaveWorkRateAndCurrency: (currencySymbol: String, hourlyRate: Double) -> Unit = { _, _ -> },
    onToggleNotifications: (Boolean) -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onExportBackup: () -> Unit = {},
    onExportCsv: () -> Unit = {},
    onRestoreBackup: () -> Unit = {},
    onReplayTutorial: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val context = LocalContext.current
    val currency = state.currencySymbol
    val appVersion = remember(context) {
        AppUpdateManager.getInstalledVersionName(context)
    }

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
                text = "Profile",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "profile_identity", contentType = "identity") {
                ProfileIdentityCard(
                    userName = state.userName,
                    jobTitle = state.jobTitle,
                    workplace = state.workplace,
                    workType = state.workType,
                    targetWeeklyHours = state.targetWeeklyHours,
                    currencySymbol = currency,
                    defaultHourlyRate = state.defaultHourlyRate,
                    onClick = { onOpenSheet(ActiveSettingsSheet.ACCOUNT) }
                )
            }

            item(key = "profile_snapshot", contentType = "snapshot") {
                ProfileSnapshotGlassCard(
                    currencySymbol = currency,
                    totalShifts = state.totalShifts,
                    totalHoursWorked = state.totalHoursWorked,
                    totalEarnings = state.totalEarnings,
                    totalExpenses = state.totalExpenses
                )
            }

            item(key = "profile_work_rate", contentType = "work_rate") {
                ProfileWorkRateAndCurrencyCard(
                    currencySymbol = currency,
                    defaultHourlyRate = state.defaultHourlyRate,
                    onSaveWorkRateAndCurrency = onSaveWorkRateAndCurrency
                )
            }

            item(key = "profile_security_and_data", contentType = "security_and_data") {
                ProfileSecurityAndDataCard(
                    appLockEnabled = state.settings.appLockEnabled,
                    appLockMethod = state.settings.appLockMethod,
                    onToggleAppLock = onToggleAppLock,
                    onConfigureAppLock = { onOpenSheet(ActiveSettingsSheet.APP_LOCK) },
                    onExportBackup = onExportBackup,
                    onExportCsv = onExportCsv,
                    onRestoreBackup = onRestoreBackup
                )
            }

            item(key = "profile_app_preferences", contentType = "app_preferences") {
                ProfileGlassSettingsCard(title = "Preferences & App") {
                    ProfilePitchBlackSwitchRow(
                        iconRes = R.drawable.ic_lucide_bell,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Notifications",
                        checked = state.settings.notificationsEnabled,
                        onCheckedChange = onToggleNotifications,
                        onRowClick = { onOpenSheet(ActiveSettingsSheet.NOTIFICATIONS) }
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_wallet,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Budgets",
                        trailingText = if (state.monthlyBudget > 0.0) {
                            ShiftlyFormatters.formatCurrency(currency, state.monthlyBudget)
                        } else {
                            "Off"
                        },
                        onClick = { onOpenSheet(ActiveSettingsSheet.BUDGETS) }
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_rotate_ccw,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Check for Updates",
                        trailingText = "Version $appVersion",
                        onClick = { onOpenSheet(ActiveSettingsSheet.CHECK_UPDATES) }
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_file_text,
                        iconTint = Color(0xFFFFFFFF),
                        title = "View Log",
                        onClick = { onOpenSheet(ActiveSettingsSheet.VIEW_LOG) }
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_sparkles,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Features",
                        onClick = { onOpenSheet(ActiveSettingsSheet.FEATURE_GUIDE) }
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_rotate_ccw,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Tutorial",
                        onClick = onReplayTutorial
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_message_square,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Feedback",
                        onClick = { onOpenSheet(ActiveSettingsSheet.FEEDBACK) }
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_file_text,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Terms",
                        onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_TERMS) }
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_lock,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Privacy",
                        onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_PRIVACY) }
                    )
                    ProfilePitchBlackRow(
                        iconRes = R.drawable.ic_lucide_info,
                        iconTint = Color(0xFFFFFFFF),
                        title = "Disclaimer",
                        onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_DISCLAIMER) }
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

// =============================================================================
// High-Fidelity Previews
// =============================================================================

private fun previewProfileState(): ProfileUiState = ProfileUiState(
    userName = "James",
    defaultHourlyRate = 96.38,
    currencySymbol = "₱",
    monthlyBudget = 3000.0,
    savingsBuffer = 0.0,
    totalShifts = 18,
    totalHoursWorked = 82.5,
    totalEarnings = 8420.0,
    totalExpenses = 3190.0,
    settings = ShiftlySettingsSnapshot(
        notificationsEnabled = true,
        payCycleSchedule = "15th & 30th",
        paydayReminderEnabled = true,
        shiftReminderEnabled = true,
        billReminderEnabled = true,
        savingsReminderEnabled = true,
        savingsGoalTitle = "Laptop Fund",
        savingsGoalTarget = 5000.0,
        categoryBudgets = listOf(
            CategoryBudgetSetting("Food", 1400.0),
            CategoryBudgetSetting("Transport", 600.0),
            CategoryBudgetSetting("Supplies", 550.0),
            CategoryBudgetSetting("Bills", 450.0)
        ),
        managedCategories = listOf(
            ManagedCategorySetting("Food", true),
            ManagedCategorySetting("Transport", true),
            ManagedCategorySetting("Bills", true),
            ManagedCategorySetting("Supplies", true),
            ManagedCategorySetting("Savings", true),
            ManagedCategorySetting("Other", true)
        ),
        recurringEntries = listOf(
            RecurringEntrySetting("r1", "Weekly Allowance", 1500.0, "Weekly", isIncome = true, isEnabled = true),
            RecurringEntrySetting("r2", "Campus Wi-Fi & Cloud", 199.0, "Monthly", isIncome = false, isEnabled = true, category = "Bills")
        ),
        appLockEnabled = true,
        appLockMethod = "PIN & Fingerprint",
        hasAppLockPin = true,
        appLockPinHash = ""
    )
)

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Profile Trensit Monochrome OLED")
@Composable
private fun ProfileSnapshotAndBackupPreview() {
    ShiftlyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000))
        ) {
            ProfileScreenContent(
                state = previewProfileState(),
                onOpenSheet = {},
                onToggleNotifications = {},
                onToggleAppLock = {}
            )
            FloatingPillBottomBar(
                items = Screen.bottomNavItems,
                isSelected = { it == Screen.Profile },
                onSelect = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Profile Settings List OLED")
@Composable
private fun ProfileSettingsListPreview() {
    ShiftlyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000))
        ) {
            ProfileScreenContent(
                state = previewProfileState(),
                onOpenSheet = {},
                onToggleNotifications = {},
                onToggleAppLock = {},
                listState = rememberLazyListState(initialFirstVisibleItemIndex = 2)
            )
            FloatingPillBottomBar(
                items = Screen.bottomNavItems,
                isSelected = { it == Screen.Profile },
                onSelect = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
