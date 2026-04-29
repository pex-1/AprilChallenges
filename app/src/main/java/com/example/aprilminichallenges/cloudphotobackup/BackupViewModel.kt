import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface BackupUiState {
    data object Ready : BackupUiState
    data class BackingUp(val uploaded: Int) : BackupUiState
    data class Paused(val uploaded: Int) : BackupUiState
    data class Completed(val total: Int) : BackupUiState
}

class BackupViewModel(private val app: Application) : AndroidViewModel(app) {

    private val workManager = WorkManager.getInstance(app)

    private val _uiState = MutableStateFlow<BackupUiState>(BackupUiState.Ready)
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    // In-memory cache — always up to date, no suspend needed in onAvailable
    private var lastProgress = 0
    private var backupActive = false

    init {
        observeWork()
        restoreStateFromDataStore()
        registerNetworkCallback()
    }

    fun startBackup() {
        lastProgress = 0
        backupActive = true
        viewModelScope.launch {
            app.backupDataStore.edit { it[KEY_SAVED_PROGRESS] = 0 }
        }
        enqueueWork()
    }

    fun reset() {
        backupActive = false
        workManager.cancelUniqueWork(BackupWorker.WORK_NAME)
        viewModelScope.launch {
            app.backupDataStore.edit { it[KEY_SAVED_PROGRESS] = 0 }
        }
        lastProgress = 0
        _uiState.value = BackupUiState.Ready
    }

    private fun restoreStateFromDataStore() {
        viewModelScope.launch {
            val saved = app.backupDataStore.data.first()[KEY_SAVED_PROGRESS] ?: 0
            if (saved > 0) {
                lastProgress = saved
                backupActive = true
            }
        }
    }

    private fun registerNetworkCallback() {
        val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.registerNetworkCallback(
            NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build(),
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    // backupActive is in-memory — no coroutine, no IO, fires instantly
                    if (backupActive && lastProgress < BackupWorker.TOTAL_PHOTOS) {
                        // REPLACE is intentional here: the old work is SUCCEEDED (stopped
                        // worker exits with success), so KEEP would no-op. REPLACE starts
                        // a fresh worker which reads DataStore and resumes from lastProgress.
                        enqueueWork()
                    }
                }
            }
        )
    }

    private fun enqueueWork() {
        val request = OneTimeWorkRequestBuilder<BackupWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        workManager.enqueueUniqueWork(
            BackupWorker.WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun observeWork() {
        viewModelScope.launch {
            workManager
                .getWorkInfosForUniqueWorkFlow(BackupWorker.WORK_NAME)
                .collect { infos ->
                    val info = infos.firstOrNull() ?: return@collect

                    when (info.state) {
                        WorkInfo.State.RUNNING -> {
                            val progress = info.progress.getInt(
                                BackupWorker.KEY_PROGRESS, lastProgress
                            )
                            lastProgress = progress
                            _uiState.value = BackupUiState.BackingUp(progress)
                        }

                        WorkInfo.State.ENQUEUED -> {
                            if (lastProgress > 0) {
                                _uiState.value = BackupUiState.Paused(lastProgress)
                            }
                        }

                        WorkInfo.State.SUCCEEDED -> {
                            val finalProgress = info.outputData.getInt(
                                BackupWorker.KEY_PROGRESS, lastProgress
                            )
                            if (finalProgress == BackupWorker.TOTAL_PHOTOS) {
                                backupActive = false
                                _uiState.value = BackupUiState.Completed(BackupWorker.TOTAL_PHOTOS)
                            }
                            // else: stopped mid-way, stay Paused until onAvailable fires
                        }

                        WorkInfo.State.CANCELLED -> Unit
                        else -> Unit
                    }
                }
        }
    }
}