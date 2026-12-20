package com.example.shiftly.ui.screens.profile

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.utils.AppUpdateManager
import com.example.shiftly.utils.ReleaseLogEntry
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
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
data class ProfileUiState(
    val notificationsEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val lastBackupMillis: Long = 0L
)

class ProfileViewModel(
    private val repository: ShiftlyRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = repository.settingsSnapshot
        .map { settings ->
            ProfileUiState(
                notificationsEnabled = settings.notificationsEnabled,
                themeMode = settings.themeMode,
                lastBackupMillis = settings.lastBackupMillis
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

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateNotificationsEnabled(enabled)
            if (enabled) {
                repository.syncInAppNotifications()
            }
        }
    }

    fun exportBackup(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            onResult(runCatching { repository.generateOfflineBackupSummary() })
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

    private var updateCheckJob: Job? = null
    private var updateDownloadJob: Job? = null
    private var viewLogJob: Job? = null
    private var lastAvailableUpdate: UpdateState.Available? = null

    fun checkForUpdates(currentVersion: String) {
        if (_updateState.value is UpdateState.Downloading) return
        updateCheckJob?.cancel()
        updateCheckJob = viewModelScope.launch {
            _updateState.value = UpdateState.Checking
            val result = withContext(Dispatchers.IO) {
                withTimeoutOrNull(5_000L) {
                    AppUpdateManager.checkForUpdate(currentVersion)
                }
            }
            if (result == null) {
                _updateState.value = UpdateState.Error("Unable to check for updates")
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
                    val message = error.message?.takeIf { it.isNotBlank() }
                        ?: "Unable to check for updates"
                    _updateState.value = UpdateState.Error(message)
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
                withTimeoutOrNull(5_000L) {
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
        super.onCleared()
        updateCheckJob?.cancel()
        updateDownloadJob?.cancel()
        viewLogJob?.cancel()
    }

    class Factory(private val repository: ShiftlyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(repository) as T
        }
    }
}
