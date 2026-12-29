package com.example.shiftly.ui.screens.profile

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.backup.CsvExportKind
import com.example.shiftly.data.backup.CsvExportPreview
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.local.PaydayAutoSplitRule
import com.example.shiftly.data.local.ShiftTimePreset
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.utils.AppUpdateManager
import com.example.shiftly.utils.CutoffSchedule
import com.example.shiftly.utils.ReleaseLogEntry
import com.example.shiftly.utils.ShiftlyFormatters
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

@Immutable
sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val currentVersion: String) : UpdateState
    data class Available(
        val currentVersion: String,
        val latestVersion: String,
        val changelogBullets: List<String>,
        val downloadUrl: String,
        val sizeBytes: Long
    ) : UpdateState
    data class Downloading(
        val latestVersion: String,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val percent: Int,
        val speedBytesPerSec: Long
    ) : UpdateState
    data class ReadyToInstall(
        val latestVersion: String,
        val apkFile: File
    ) : UpdateState
    data class Error(val message: String) : UpdateState
}

@Immutable
sealed interface ViewLogState {
    data object Loading : ViewLogState
    data class Loaded(
        val entries: List<ReleaseLogEntry>,
        val isOfflineFallback: Boolean = false
    ) : ViewLogState
}

@Immutable
sealed interface CsvPreviewState {
    data object Hidden : CsvPreviewState
    data class Loading(val kind: CsvExportKind) : CsvPreviewState
    data class Ready(val preview: CsvExportPreview) : CsvPreviewState
    data class Error(val kind: CsvExportKind, val message: String) : CsvPreviewState
}

@Immutable
data class ProfileUiState(
    val notificationsEnabled: Boolean = true,
    val balancesHidden: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val lastBackupMillis: Long = 0L,
    val currencySymbol: String = "₱",
    val defaultHourlyRate: Double = 0.0,
    val cutoffSchedule: CutoffSchedule = CutoffSchedule.SEMI_MONTHLY_1_15,
    val customCutoffFirstDay: Int = 15,
    val customCutoffSecondDay: Int = 31,
    val defaultBreakMinutes: Int = 0,
    val shiftTimePresets: List<ShiftTimePreset> = emptyList(),
    val paydayAutoSplitRule: PaydayAutoSplitRule = PaydayAutoSplitRule(),
    val shiftReminderHour: Int = 12,
    val shiftReminderMinute: Int = 0,
    val appLockEnabled: Boolean = false,
    val hasAppPin: Boolean = false,
    val customExpenseCategories: List<String> = emptyList(),
    val hiddenDefaultExpenseCategories: List<String> = emptyList(),
    val totalRecordsCount: Int = 0
)

class ProfileViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    private val recordCountFlow = combine(
        repository.allShifts,
        repository.allExpenses,
        repository.balancesHidden
    ) { shifts, expenses, hidden -> (shifts.size + expenses.size) to hidden }

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.settingsSnapshot,
        repository.currencySymbol,
        repository.defaultHourlyRate,
        repository.hasCardVaultPin,
        recordCountFlow
    ) { settings, currency, hourlyRate, hasPin, recordAndPrivacy ->
        ProfileUiState(
            notificationsEnabled = settings.notificationsEnabled,
            balancesHidden = recordAndPrivacy.second,
            themeMode = settings.themeMode,
            lastBackupMillis = settings.lastBackupMillis,
            currencySymbol = currency,
            defaultHourlyRate = hourlyRate,
            cutoffSchedule = settings.cutoffSchedule,
            customCutoffFirstDay = settings.customCutoffFirstDay,
            customCutoffSecondDay = settings.customCutoffSecondDay,
            defaultBreakMinutes = settings.defaultBreakMinutes,
            shiftTimePresets = settings.shiftTimePresets,
            paydayAutoSplitRule = settings.paydayAutoSplitRule,
            shiftReminderHour = settings.shiftReminderHour,
            shiftReminderMinute = settings.shiftReminderMinute,
            appLockEnabled = settings.appLockEnabled,
            hasAppPin = hasPin,
            customExpenseCategories = settings.customExpenseCategories,
            hiddenDefaultExpenseCategories = settings.hiddenDefaultExpenseCategories,
            totalRecordsCount = recordAndPrivacy.first
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState()
        )

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
        }
    }

    fun setBalancesHidden(hidden: Boolean) {
        viewModelScope.launch {
            repository.setBalancesHidden(hidden)
        }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            repository.updateCurrencySymbol(symbol)
        }
    }

    fun setDefaultHourlyRate(rate: Double) {
        viewModelScope.launch {
            if (rate.isFinite() && rate > 0.0) {
                repository.updateDefaultHourlyRate(rate)
            }
        }
    }

    fun setCutoffSchedule(schedule: CutoffSchedule) {
        viewModelScope.launch {
            repository.updateCutoffSchedule(schedule)
        }
    }

    fun setCustomCutoffDays(firstDay: Int, secondDay: Int) {
        viewModelScope.launch {
            repository.updateCustomCutoffDays(firstDay, secondDay)
        }
    }

    fun setDefaultBreakMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.updateDefaultBreakMinutes(minutes)
        }
    }

    fun saveShiftTemplate(
        name: String,
        startHour24: Int,
        startMinute: Int,
        endHour24: Int,
        endMinute: Int
    ) {
        val safeStartH = startHour24.coerceIn(0, 23)
        val safeStartM = startMinute.coerceIn(0, 59)
        val safeEndH = endHour24.coerceIn(0, 23)
        val safeEndM = endMinute.coerceIn(0, 59)
        val shiftType = com.example.shiftly.data.local.WorkShiftType.fromSavedName(name)
            ?: com.example.shiftly.data.local.WorkShiftType.inferFromTime(safeStartH, safeStartM, safeEndH, safeEndM)
        val current = uiState.value.shiftTimePresets
        val exists = current.any {
            it.resolvedWorkShiftType == shiftType &&
                it.startHour24 == safeStartH &&
                it.startMinute == safeStartM &&
                it.endHour24 == safeEndH &&
                it.endMinute == safeEndM
        }
        if (exists) return
        val label = "${ShiftlyFormatters.formatCompact12h(safeStartH, safeStartM)} – ${ShiftlyFormatters.formatCompact12h(safeEndH, safeEndM)}"
        val updated = ShiftTimePreset.normalizePresetNames(
            current + ShiftTimePreset(
                id = "p_${System.currentTimeMillis()}",
                label = label,
                startHour24 = safeStartH,
                startMinute = safeStartM,
                endHour24 = safeEndH,
                endMinute = safeEndM,
                name = shiftType.label
            )
        )
        viewModelScope.launch {
            repository.updateShiftTimePresets(updated)
        }
    }

    fun updateShiftTemplate(
        presetId: String,
        name: String,
        startHour24: Int,
        startMinute: Int,
        endHour24: Int,
        endMinute: Int
    ) {
        val safeStartH = startHour24.coerceIn(0, 23)
        val safeStartM = startMinute.coerceIn(0, 59)
        val safeEndH = endHour24.coerceIn(0, 23)
        val safeEndM = endMinute.coerceIn(0, 59)
        val shiftType = com.example.shiftly.data.local.WorkShiftType.fromSavedName(name)
            ?: com.example.shiftly.data.local.WorkShiftType.inferFromTime(safeStartH, safeStartM, safeEndH, safeEndM)
        val label = "${ShiftlyFormatters.formatCompact12h(safeStartH, safeStartM)} – ${ShiftlyFormatters.formatCompact12h(safeEndH, safeEndM)}"
        val updated = ShiftTimePreset.normalizePresetNames(
            uiState.value.shiftTimePresets.map { preset ->
                if (preset.id == presetId) {
                    preset.copy(
                        label = label,
                        startHour24 = safeStartH,
                        startMinute = safeStartM,
                        endHour24 = safeEndH,
                        endMinute = safeEndM,
                        name = shiftType.label
                    )
                } else {
                    preset
                }
            }
        )
        viewModelScope.launch {
            repository.updateShiftTimePresets(updated)
        }
    }

    fun deleteShiftTemplate(presetId: String) {
        val updated = ShiftTimePreset.normalizePresetNames(
            uiState.value.shiftTimePresets.filterNot { it.id == presetId }
        )
        viewModelScope.launch {
            repository.updateShiftTimePresets(updated)
        }
    }

    fun updatePaydayAutoSplitRule(rule: PaydayAutoSplitRule) {
        viewModelScope.launch {
            repository.updatePaydayAutoSplitRule(rule)
        }
    }

    fun setShiftReminderHour(hour24: Int) {
        viewModelScope.launch {
            repository.updateShiftReminderHour(hour24)
        }
    }

    fun setShiftReminderTime(hour24: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateShiftReminderTime(hour24, minute)
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAppLockEnabled(enabled)
        }
    }

    fun addCustomExpenseCategory(name: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            onDone(repository.addCustomExpenseCategory(name))
        }
    }

    fun renameCustomExpenseCategory(oldName: String, newName: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            onDone(repository.renameCustomExpenseCategory(oldName, newName))
        }
    }

    fun removeCustomExpenseCategory(name: String) {
        viewModelScope.launch {
            repository.removeCustomExpenseCategory(name)
        }
    }

    fun toggleDefaultExpenseCategory(name: String) {
        viewModelScope.launch {
            repository.toggleDefaultExpenseCategory(name)
        }
    }

    fun resetDefaultExpenseCategories() {
        viewModelScope.launch {
            repository.resetDefaultExpenseCategories()
        }
    }

    fun saveAppPin(pin: String, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.setCardVaultPin(pin)
            onSaved()
        }
    }

    fun verifyAppPin(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(repository.verifyCardVaultPin(pin))
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateNotificationsEnabled(enabled)
            if (enabled) {
                repository.syncInAppNotifications()
            }
        }
    }

    fun exportBackup(onResult: (Result<File>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { repository.generateOfflineBackupZipFile() })
        }
    }

    fun restoreBackupBytes(bytes: ByteArray, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.restoreFromBackupBytes(bytes))
        }
    }

    fun exportShiftsCsv(onResult: (Result<File>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { repository.generateShiftsCsvExportFile() })
        }
    }

    fun exportExpensesCsv(onResult: (Result<File>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { repository.generateExpensesCsvExportFile() })
        }
    }

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _viewLogState = MutableStateFlow<ViewLogState>(ViewLogState.Loading)
    val viewLogState: StateFlow<ViewLogState> = _viewLogState.asStateFlow()

    private val _csvPreviewState = MutableStateFlow<CsvPreviewState>(CsvPreviewState.Hidden)
    val csvPreviewState: StateFlow<CsvPreviewState> = _csvPreviewState.asStateFlow()

    private var updateCheckJob: Job? = null
    private var updateDownloadJob: Job? = null
    private var viewLogJob: Job? = null
    private var csvPreviewJob: Job? = null
    private var lastAvailableUpdate: UpdateState.Available? = null
    private var lastSilentUpdateCheckAtMillis: Long = 0L

    fun openCsvPreview(kind: CsvExportKind) {
        csvPreviewJob?.cancel()
        csvPreviewJob = viewModelScope.launch {
            _csvPreviewState.value = CsvPreviewState.Loading(kind)
            runCatching { repository.buildCsvPreview(kind) }.fold(
                onSuccess = { preview ->
                    _csvPreviewState.value = CsvPreviewState.Ready(preview)
                },
                onFailure = { err ->
                    _csvPreviewState.value = CsvPreviewState.Error(
                        kind = kind,
                        message = err.message ?: "Could not prepare CSV preview"
                    )
                }
            )
        }
    }

    fun closeCsvPreview() {
        csvPreviewJob?.cancel()
        csvPreviewJob = null
        _csvPreviewState.value = CsvPreviewState.Hidden
    }

    fun checkForUpdates(currentVersion: String, silent: Boolean = false) {
        val currentState = _updateState.value
        if (currentState is UpdateState.Downloading) return
        if (silent && (currentState is UpdateState.ReadyToInstall || currentState is UpdateState.Checking)) return
        val nowMillis = System.currentTimeMillis()
        if (silent &&
            currentState !is UpdateState.Idle &&
            currentState !is UpdateState.Error &&
            nowMillis - lastSilentUpdateCheckAtMillis < 120_000L
        ) {
            return
        }
        if (silent) {
            lastSilentUpdateCheckAtMillis = nowMillis
        }
        updateCheckJob?.cancel()
        updateCheckJob = viewModelScope.launch {
            if (!silent || currentState is UpdateState.Idle) {
                _updateState.value = UpdateState.Checking
            }
            val result = withContext(Dispatchers.IO) {
                withTimeoutOrNull(14_000L) {
                    AppUpdateManager.checkForUpdate(currentVersion)
                }
            }
            if (result == null) {
                if (!silent || _updateState.value !is UpdateState.Available) {
                    _updateState.value = UpdateState.Error("Connection timed out")
                }
                return@launch
            }
            result.fold(
                onSuccess = { release ->
                    if (release != null) {
                        val available = UpdateState.Available(
                            currentVersion = currentVersion,
                            latestVersion = release.versionName,
                            changelogBullets = release.changelogBullets,
                            downloadUrl = release.downloadUrl,
                            sizeBytes = release.sizeBytes
                        )
                        lastAvailableUpdate = available
                        _updateState.value = available
                    } else {
                        lastAvailableUpdate = null
                        _updateState.value = UpdateState.UpToDate(currentVersion)
                    }
                },
                onFailure = { error ->
                    if (!silent || _updateState.value !is UpdateState.Available) {
                        val message = error.message?.takeIf { it.isNotBlank() }
                            ?: "Unable to check for updates"
                        _updateState.value = UpdateState.Error(message)
                    }
                }
            )
        }
    }

    fun startUpdateDownload(context: Context) {
        val available = (_updateState.value as? UpdateState.Available)
            ?: lastAvailableUpdate
            ?: return
        val appContext = context.applicationContext

        updateDownloadJob?.cancel()
        updateDownloadJob = viewModelScope.launch {
            _updateState.value = UpdateState.Downloading(
                latestVersion = available.latestVersion,
                downloadedBytes = 0L,
                totalBytes = available.sizeBytes,
                percent = 0,
                speedBytesPerSec = 0L
            )
            try {
                AppUpdateManager.downloadApk(
                    context = appContext,
                    downloadUrl = available.downloadUrl,
                    expectedSizeBytes = available.sizeBytes
                ).collect { progress ->
                    _updateState.value = UpdateState.Downloading(
                        latestVersion = available.latestVersion,
                        downloadedBytes = progress.downloadedBytes,
                        totalBytes = progress.totalBytes,
                        percent = progress.percent,
                        speedBytesPerSec = progress.speedBytesPerSec
                    )
                }
                val apkFile = AppUpdateManager.getDownloadedApkFile(appContext)
                if (apkFile.exists() && apkFile.length() > 0L) {
                    _updateState.value = UpdateState.ReadyToInstall(
                        latestVersion = available.latestVersion,
                        apkFile = apkFile
                    )
                } else {
                    _updateState.value = UpdateState.Error("Downloaded installer file was not found.")
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (error: Throwable) {
                val message = error.message?.takeIf { it.isNotBlank() }
                    ?: "Download failed. Please try again."
                _updateState.value = UpdateState.Error(message)
            }
        }
    }

    fun cancelUpdateDownload(context: Context) {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        AppUpdateManager.cleanUpStaleApks(context.applicationContext)
        _updateState.value = lastAvailableUpdate ?: UpdateState.Idle
    }

    fun dismissUpdateSheet(context: Context) {
        if (_updateState.value is UpdateState.Downloading) {
            cancelUpdateDownload(context)
        }
        updateCheckJob?.cancel()
        updateCheckJob = null
        if (_updateState.value !is UpdateState.ReadyToInstall) {
            _updateState.value = UpdateState.Idle
        }
    }

    fun openViewLog() {
        viewLogJob?.cancel()
        viewLogJob = viewModelScope.launch {
            _viewLogState.value = ViewLogState.Loading
            val result = withContext(Dispatchers.IO) {
                withTimeoutOrNull(15_000L) {
                    AppUpdateManager.fetchReleaseHistory()
                }
            }
            if (result == null) {
                _viewLogState.value = ViewLogState.Loaded(
                    entries = AppUpdateManager.LOCAL_FALLBACK_RELEASE_LOG,
                    isOfflineFallback = true
                )
                return@launch
            }
            result.fold(
                onSuccess = { entries ->
                    if (entries.isNotEmpty()) {
                        _viewLogState.value = ViewLogState.Loaded(
                            entries = entries,
                            isOfflineFallback = false
                        )
                    } else {
                        _viewLogState.value = ViewLogState.Loaded(
                            entries = AppUpdateManager.LOCAL_FALLBACK_RELEASE_LOG,
                            isOfflineFallback = true
                        )
                    }
                },
                onFailure = {
                    _viewLogState.value = ViewLogState.Loaded(
                        entries = AppUpdateManager.LOCAL_FALLBACK_RELEASE_LOG,
                        isOfflineFallback = true
                    )
                }
            )
        }
    }

    override fun onCleared() {
        updateCheckJob?.cancel()
        updateDownloadJob?.cancel()
        viewLogJob?.cancel()
        csvPreviewJob?.cancel()
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(repository) as T
        }
    }
}
