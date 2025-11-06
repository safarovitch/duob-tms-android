package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import tj.abad.duobtms.data.repository.ApplicationRepository

@HiltWorker
class ApplicationSyncToServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val applicationRepository: ApplicationRepository
) : CoroutineWorker(context, workerParameters) {

    companion object {
        private const val MAX_RETRY_ATTEMPTS = 5
    }

    override suspend fun doWork(): Result {
        return try {
            val applicationId = inputData.getString("APPLICATION_ID")
            val isUpdating = inputData.getBoolean("IS_UPDATING", false)
            
            if (applicationId == null) {
                Timber.e("ApplicationSyncToServerWorker: applicationId is null")
                return Result.failure()
            }
            
            Timber.d("ApplicationSyncToServerWorker: Syncing application $applicationId, isUpdating=$isUpdating")
            applicationRepository.syncApplication(applicationId, isUpdating)
            Timber.d("ApplicationSyncToServerWorker: Successfully synced application $applicationId")
            Result.success()
        } catch (e: Exception) {
            val runAttemptCount = runAttemptCount
            Timber.e(e, "ApplicationSyncToServerWorker: Failed to sync application (attempt $runAttemptCount)")
            
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) {
                Timber.e("ApplicationSyncToServerWorker: Max retry attempts reached, failing permanently")
                return Result.failure()
            }
            
            Result.retry()
        }
    }
}