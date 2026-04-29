import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

val Context.backupDataStore by preferencesDataStore(name = "backup_prefs")
val KEY_SAVED_PROGRESS = intPreferencesKey("saved_progress")

class BackupWorker(
    private val context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "cloud_photo_backup"
        const val TOTAL_PHOTOS = 200
        const val KEY_PROGRESS = "progress"
    }

    override suspend fun doWork(): Result {
        // Always resume from last persisted position
        val startFrom = context.backupDataStore.data
            .first()[KEY_SAVED_PROGRESS] ?: 0

        for (i in startFrom until TOTAL_PHOTOS) {
            if (isStopped) {
                // Worker was stopped (network lost) — progress is already saved, just exit
                return Result.success()
            }

            delay(100L)

            val uploaded = i + 1
            context.backupDataStore.edit { it[KEY_SAVED_PROGRESS] = uploaded }
            setProgress(Data.Builder().putInt(KEY_PROGRESS, uploaded).build())
        }

        // Done — clear saved progress
        context.backupDataStore.edit { it[KEY_SAVED_PROGRESS] = 0 }

        return Result.success(Data.Builder().putInt(KEY_PROGRESS, TOTAL_PHOTOS).build())
    }
}
