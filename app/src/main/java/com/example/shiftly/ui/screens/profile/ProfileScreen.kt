package com.example.shiftly.ui.screens.profile

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import com.example.shiftly.data.backup.CsvExportKind
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.screens.CardVaultPinSheet
import com.example.shiftly.ui.screens.canUseBiometrics
import com.example.shiftly.ui.screens.launchBiometricPrompt
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.AppUpdateManager
import com.example.shiftly.utils.BackupFreshnessHelper
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.CutoffSchedule
import com.example.shiftly.workers.ShiftlyDailyWorker
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.theme.GoogleSansFontFamily

private const val DEVELOPER_FEEDBACK_EMAIL = "jameschristian.huelar24@gmail.com"
private val BACKUP_PICKER_MIME_TYPES = arrayOf("application/zip", "application/json", "text/plain", "*/*")

private enum class ActiveSettingsSheet {
    FEEDBACK,
    LEGAL_TERMS,
    LEGAL_PRIVACY,
    LEGAL_DISCLAIMER,
    VIEW_LOG,
    CURRENCY,
    HOURLY_RATE,
    CUTOFF_SCHEDULE,
    DEFAULT_BREAK,
    SHIFT_REMINDER_TIME,
    CUSTOM_CATEGORIES
}

private enum class SettingsPinFlow {
    ENABLE_APP_LOCK,
    VERIFY_BEFORE_CHANGE,
    CREATE_NEW_PIN
}

private val CURRENCY_OPTIONS = listOf(
    SettingsPickerOption("₱", "₱ × Philippine Peso", "PHP"),
    SettingsPickerOption("$", "$ × US Dollar", "USD"),
    SettingsPickerOption("€", "€ × Euro", "EUR"),
    SettingsPickerOption("£", "£ × British Pound", "GBP"),
    SettingsPickerOption("¥", "¥ × Japanese Yen", "JPY"),
    SettingsPickerOption("S$", "S$ × Singapore Dollar", "SGD"),
    SettingsPickerOption("A$", "A$ × Australian Dollar", "AUD"),
    SettingsPickerOption("₩", "₩ × South Korean Won", "KRW")
)

private fun formatCategoriesSummary(customCount: Int, hiddenCount: Int): String = when {
    customCount == 0 && hiddenCount == 0 -> "Default categories"
    customCount > 0 && hiddenCount == 0 -> "$customCount custom added"
    customCount == 0 && hiddenCount > 0 -> "$hiddenCount hidden"
    else -> "$customCount custom × $hiddenCount hidden"
}

private fun formatCurrencyOption(symbol: String): String {
    return CURRENCY_OPTIONS.firstOrNull { it.value == symbol }?.title ?: symbol
}

@Composable
fun ProfileScreen(
    repository: ShiftlyRepository,
    onBack: (() -> Unit)? = null,
    onShowMessage: (String) -> Unit = {},
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory(repository))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val viewLogState by viewModel.viewLogState.collectAsStateWithLifecycle()
    val csvPreviewState by viewModel.csvPreviewState.collectAsStateWithLifecycle()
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
    var activePinFlow by remember { mutableStateOf<SettingsPinFlow?>(null) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    LaunchedEffect(installedVersion) {
        viewModel.checkForUpdates(
            currentVersion = installedVersion,
            silent = updateState is UpdateState.Available || updateState is UpdateState.ReadyToInstall
        )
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

    val triggerBackupShare: () -> Unit = {
        viewModel.exportBackup { result ->
            result.fold(
                onSuccess = { zipFile ->
                    val launched = shareExportFile(
                        context = context,
                        file = zipFile,
                        mimeType = "application/zip",
                        chooserTitle = "Export Shifty Backup"
                    )
                    if (launched) {
                        onShowMessage("Backup ZIP ready to share")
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
        onExportBackup = triggerBackupShare,
        onExportCsv = { showCsvExportPicker = true },
        onRestoreBackup = { showRestoreConfirmSheet = true },
        onToggleAppLock = { enabled ->
            if (enabled) {
                if (state.hasAppPin) {
                    viewModel.setAppLockEnabled(true)
                    onShowMessage("App lock turned on")
                } else {
                    activePinFlow = SettingsPinFlow.ENABLE_APP_LOCK
                }
            } else {
                viewModel.setAppLockEnabled(false)
                onShowMessage("App lock turned off")
            }
        },
        onChangePin = {
            activePinFlow = if (state.hasAppPin) {
                SettingsPinFlow.VERIFY_BEFORE_CHANGE
            } else {
                SettingsPinFlow.CREATE_NEW_PIN
            }
        }
    )

    activePinFlow?.let { flow ->
        val biometricsAvailable = remember(context) { canUseBiometrics(context) }
        val isVerifyStep = flow == SettingsPinFlow.VERIFY_BEFORE_CHANGE
        key(flow) {
            CardVaultPinSheet(
                hasExistingPin = isVerifyStep,
                onDismiss = { activePinFlow = null },
                onCreatePin = { newPin ->
                    viewModel.saveAppPin(newPin) {
                        if (flow == SettingsPinFlow.ENABLE_APP_LOCK) {
                            viewModel.setAppLockEnabled(true)
                            onShowMessage("PIN saved and app lock turned on")
                        } else {
                            onShowMessage("PIN updated")
                        }
                        activePinFlow = null
                    }
                },
                onVerifyPin = { enteredPin, onResult ->
                    viewModel.verifyAppPin(enteredPin) { ok ->
                        onResult(ok)
                        if (ok) {
                            activePinFlow = SettingsPinFlow.CREATE_NEW_PIN
                        }
                    }
                },
                onUseBiometrics = if (isVerifyStep && biometricsAvailable) {
                    {
                        launchBiometricPrompt(
                            context = context,
                            title = "Verify identity",
                            subtitle = "Confirm to change your PIN",
                            onSuccess = { activePinFlow = SettingsPinFlow.CREATE_NEW_PIN },
                            onFallbackPin = {}
                        )
                    }
                } else {
                    null
                }
            )
        }
    }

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
            onExportShifts = { viewModel.openCsvPreview(CsvExportKind.SHIFTS) },
            onExportExpenses = { viewModel.openCsvPreview(CsvExportKind.EXPENSES) },
            onDismiss = { showCsvExportPicker = false }
        )
    }

    if (csvPreviewState !is CsvPreviewState.Hidden) {
        CsvPreviewFullScreen(
            state = csvPreviewState,
            onDismiss = { viewModel.closeCsvPreview() },
            onRetry = { kind -> viewModel.openCsvPreview(kind) },
            onCopyRaw = { rawCsv ->
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Shifty CSV", rawCsv))
                onShowMessage("CSV copied to clipboard")
            },
            onExport = { kind ->
                when (kind) {
                    CsvExportKind.SHIFTS -> triggerShiftsCsvShare()
                    CsvExportKind.EXPENSES -> triggerExpensesCsvShare()
                }
            }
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

        ActiveSettingsSheet.CURRENCY -> {
            SettingsOptionPickerSheet(
                title = "Currency",
                options = CURRENCY_OPTIONS,
                selectedValue = state.currencySymbol,
                onSelect = { symbol ->
                    viewModel.setCurrencySymbol(symbol)
                    onShowMessage("Currency updated to $symbol")
                },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.HOURLY_RATE -> {
            SettingsHourlyRateSheet(
                currentRate = state.defaultHourlyRate,
                currencySymbol = state.currencySymbol,
                onSave = { rate ->
                    viewModel.setDefaultHourlyRate(rate)
                    onShowMessage("Hourly rate updated")
                },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.CUTOFF_SCHEDULE -> {
            SettingsCutoffScheduleSheet(
                selectedSchedule = state.cutoffSchedule,
                customFirstDay = state.customCutoffFirstDay,
                customSecondDay = state.customCutoffSecondDay,
                onSelectPreset = { schedule ->
                    viewModel.setCutoffSchedule(schedule)
                    onShowMessage("Cutoff schedule set to ${schedule.label}")
                },
                onSaveCustomDays = { firstDay, secondDay ->
                    viewModel.setCustomCutoffDays(firstDay, secondDay)
                    val summary = CutoffCalculator.formatScheduleSummary(
                        CutoffSchedule.CUSTOM,
                        firstDay,
                        secondDay
                    )
                    onShowMessage("Cutoff schedule set to $summary")
                },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.DEFAULT_BREAK -> {
            SettingsDefaultBreakSheet(
                currentMinutes = state.defaultBreakMinutes,
                onSave = { minutes ->
                    viewModel.setDefaultBreakMinutes(minutes)
                    onShowMessage("Default meal break set to ${formatBreakDurationLabel(minutes)}")
                },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.SHIFT_REMINDER_TIME -> {
            SettingsShiftReminderTimeSheet(
                currentHour24 = state.shiftReminderHour,
                currentMinute = state.shiftReminderMinute,
                notificationsEnabled = state.notificationsEnabled,
                onSave = { hour24, minute ->
                    viewModel.setShiftReminderTime(hour24, minute)
                    onShowMessage("Shift reminder set to ${formatReminderTime(hour24, minute)}")
                },
                onDismiss = { activeSheet = null }
            )
        }

        ActiveSettingsSheet.CUSTOM_CATEGORIES -> {
            SettingsCustomCategoriesSheet(
                customCategories = state.customExpenseCategories,
                hiddenDefaultCategories = state.hiddenDefaultExpenseCategories,
                onAddCategory = { name ->
                    viewModel.addCustomExpenseCategory(name) { added ->
                        if (added) onShowMessage("Added category \"$name\"")
                    }
                },
                onRenameCategory = { oldName, newName ->
                    viewModel.renameCustomExpenseCategory(oldName, newName) { renamed ->
                        if (renamed) onShowMessage("Renamed category to \"$newName\"")
                    }
                },
                onRemoveCategory = { name ->
                    viewModel.removeCustomExpenseCategory(name)
                    onShowMessage("Removed category \"$name\"")
                },
                onToggleDefaultCategory = { name ->
                    viewModel.toggleDefaultExpenseCategory(name)
                },
                onResetDefaultCategories = {
                    viewModel.resetDefaultExpenseCategories()
                    onShowMessage("All built-in categories shown")
                },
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
    onToggleAppLock: (Boolean) -> Unit = {},
    onChangePin: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val locale = LocalConfiguration.current.locales[0]
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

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
                        top = 12.dp,
                        bottom = 12.dp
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
                        ShiftlyAnimatedIcon(
                            imageVector = PhosphorIcons.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.iconNeutral,
                            animateOnMount = true,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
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
                        top = 10.dp,
                        bottom = navBarBottomPadding + 108.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Grouped Preferences (Appearance + Notifications + Currency) with outside label
                    item(key = "settings_preferences_group", contentType = "grouped_rows") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Preferences",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .semantics { heading() }
                            )
                            SettingsOutlinedGroupBox {
                                SettingsAppearanceCard(
                                    selectedMode = state.themeMode,
                                    onSelectMode = onSelectThemeMode
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackSwitchRow(
                                    icon = PhosphorIcons.Notifications,
                                    title = "Notifications",
                                    checked = state.notificationsEnabled,
                                    onCheckedChange = onToggleAllNotifications,
                                    onRowClick = { onToggleAllNotifications(!state.notificationsEnabled) }
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.AccessTime,
                                    title = "Shift reminder time",
                                    subtitle = if (state.notificationsEnabled) {
                                        formatReminderTime(state.shiftReminderHour, state.shiftReminderMinute)
                                    } else {
                                        "${formatReminderTime(state.shiftReminderHour, state.shiftReminderMinute)} × Notifications off"
                                    },
                                    onClick = { onOpenSheet(ActiveSettingsSheet.SHIFT_REMINDER_TIME) }
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.AccountBalanceWallet,
                                    title = "Currency",
                                    subtitle = formatCurrencyOption(state.currencySymbol),
                                    onClick = { onOpenSheet(ActiveSettingsSheet.CURRENCY) }
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.ReceiptLong,
                                    title = "Expense categories",
                                    subtitle = formatCategoriesSummary(
                                        customCount = state.customExpenseCategories.size,
                                        hiddenCount = state.hiddenDefaultExpenseCategories.size
                                    ),
                                    onClick = { onOpenSheet(ActiveSettingsSheet.CUSTOM_CATEGORIES) }
                                )
                            }
                        }
                    }

                    // Work & pay settings
                    item(key = "settings_work_pay_group", contentType = "grouped_rows") {
                        val hourlyRateSubtitle = if (state.defaultHourlyRate > 0.0) {
                            String.format(locale, "%s%,.2f / hr", state.currencySymbol, state.defaultHourlyRate)
                        } else {
                            "Not set"
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Work & pay",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .semantics { heading() }
                            )
                            SettingsOutlinedGroupBox {
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.Payments,
                                    title = "Hourly rate",
                                    subtitle = hourlyRateSubtitle,
                                    onClick = { onOpenSheet(ActiveSettingsSheet.HOURLY_RATE) }
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.CalendarMonth,
                                    title = "Cutoff schedule",
                                    subtitle = CutoffCalculator.formatScheduleSummary(
                                        schedule = state.cutoffSchedule,
                                        customFirstDay = state.customCutoffFirstDay,
                                        customSecondDay = state.customCutoffSecondDay
                                    ),
                                    onClick = { onOpenSheet(ActiveSettingsSheet.CUTOFF_SCHEDULE) }
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.Restaurant,
                                    title = "Default meal break",
                                    subtitle = formatBreakDurationLabel(state.defaultBreakMinutes),
                                    onClick = { onOpenSheet(ActiveSettingsSheet.DEFAULT_BREAK) }
                                )
                            }
                        }
                    }

                    // Security settings (App Lock + Change PIN)
                    item(key = "settings_security_group", contentType = "grouped_rows") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Security",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .semantics { heading() }
                            )
                            SettingsOutlinedGroupBox {
                                ProfilePitchBlackSwitchRow(
                                    icon = PhosphorIcons.Fingerprint,
                                    title = "App lock",
                                    checked = state.appLockEnabled,
                                    onCheckedChange = onToggleAppLock,
                                    onRowClick = { onToggleAppLock(!state.appLockEnabled) }
                                )
                                if (state.hasAppPin) {
                                    SettingsGroupDivider()
                                    ProfilePitchBlackRow(
                                        icon = PhosphorIcons.Edit,
                                        title = "Change PIN",
                                        subtitle = "Shared by app lock and card vault",
                                        onClick = onChangePin
                                    )
                                }
                            }
                        }
                    }

                    item(key = "settings_backup_group", contentType = "grouped_rows") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Data",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .semantics { heading() }
                            )
                            SettingsOutlinedGroupBox {
                                val backupFreshness = remember(state.lastBackupMillis, state.totalRecordsCount) {
                                    BackupFreshnessHelper.evaluate(
                                        lastBackupMillis = state.lastBackupMillis,
                                        totalRecordsCount = state.totalRecordsCount
                                    )
                                }
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.CloudUpload,
                                    title = "Export backup",
                                    subtitle = backupFreshness.subtitle,
                                    onClick = onExportBackup
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.TableChart,
                                    title = "Export CSV",
                                    onClick = onExportCsv
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.Download,
                                    title = "Restore backup",
                                    onClick = onRestoreBackup
                                )
                            }
                        }
                    }

                    item(key = "settings_updates_group", contentType = "grouped_rows") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "App",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .semantics { heading() }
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
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.History,
                                    title = "View changelog",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.VIEW_LOG) }
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.ChatBubble,
                                    title = "Feedback",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.FEEDBACK) }
                                )
                            }
                        }
                    }

                    item(key = "settings_legal_group", contentType = "grouped_rows") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Legal",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .semantics { heading() }
                            )
                            SettingsOutlinedGroupBox {
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.Info,
                                    title = "Disclaimer",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_DISCLAIMER) }
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.Lock,
                                    title = "Privacy",
                                    onClick = { onOpenSheet(ActiveSettingsSheet.LEGAL_PRIVACY) }
                                )
                                SettingsGroupDivider()
                                ProfilePitchBlackRow(
                                    icon = PhosphorIcons.Description,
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
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = colors.textMuted,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Version $installedVersion",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansFontFamily,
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
                installedVersion = "4.6.7",
                updateState = UpdateState.UpToDate("4.6.7"),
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
