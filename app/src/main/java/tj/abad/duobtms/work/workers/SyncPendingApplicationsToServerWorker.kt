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
            
            unsyncedApplications.forEach { application ->
                try {
                    // For NOT_SYNCED, use POST (isUpdating=false)
                    // For FAILED, try POST first - if it already exists, backend will handle it
                    // Note: We can't determine if it was POSTed before from syncStatus alone
                    val isUpdating = false
                    applicationRepository.syncApplication(application.id, isUpdating)
                    Timber.d("SyncPendingApplicationsToServerWorker: Successfully synced application ${application.id}")
                } catch (e: Exception) {
                    Timber.e(e, "SyncPendingApplicationsToServerWorker: Failed to sync application ${application.id}")
                    // Continue with other applications even if one fails
                }
            }
            
            Timber.d("SyncPendingApplicationsToServerWorker: Completed syncing pending applications")
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "SyncPendingApplicationsToServerWorker: Failed to sync pending applications")
            Result.retry()
        }
    }
}

