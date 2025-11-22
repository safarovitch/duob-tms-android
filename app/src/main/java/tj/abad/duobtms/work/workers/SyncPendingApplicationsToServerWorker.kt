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
class SyncPendingApplicationsToServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val applicationRepository: ApplicationRepository
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        return try {
            Timber.d("SyncPendingApplicationsToServerWorker: Starting to sync pending applications")
            val unsyncedApplications = applicationRepository.getUnsyncedApplications()
            
            if (unsyncedApplications.isEmpty()) {
                Timber.d("SyncPendingApplicationsToServerWorker: No pending applications to sync")
                return Result.success()
            }
            
            Timber.d("SyncPendingApplicationsToServerWorker: Found ${unsyncedApplications.size} pending applications")
            
            var successCount = 0
            var failureCount = 0
            
            unsyncedApplications.forEach { application ->
                try {
                    // Determine if this is an update or new application
                    // If syncStatus is FAILED and lastSyncAttempt exists, it was likely synced before, so use PUT
                    // Otherwise, use POST for new applications
                    val isUpdating = application.syncStatus == tj.abad.duobtms.data.local.model.SyncStatus.FAILED &&
                            (application.lastSyncAttempt ?: 0) > 0
                    
                    applicationRepository.syncApplication(application.id, isUpdating)
                    successCount++
                    Timber.d("SyncPendingApplicationsToServerWorker: Successfully synced application ${application.id}")
                } catch (e: Exception) {
                    failureCount++
                    Timber.e(e, "SyncPendingApplicationsToServerWorker: Failed to sync application ${application.id}")
                    // Continue with other applications even if one fails
                }
            }
            
            Timber.d("SyncPendingApplicationsToServerWorker: Completed syncing pending applications - Success: $successCount, Failed: $failureCount")
            // Return success even if some items failed - they will be retried in next sync
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "SyncPendingApplicationsToServerWorker: Critical error during sync")
            // Only retry on critical errors that prevent the entire sync from running
            if (runAttemptCount >= 3) {
                Timber.e("SyncPendingApplicationsToServerWorker: Max retry attempts reached for critical error")
                return Result.failure()
            }
            Result.retry()
        }
    }
}

