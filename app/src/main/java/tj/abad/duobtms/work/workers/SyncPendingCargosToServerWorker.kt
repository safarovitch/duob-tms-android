package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import tj.abad.duobtms.data.repository.RoadRepository

@HiltWorker
class SyncPendingCargosToServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val roadRepository: RoadRepository
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        return try {
            Timber.d("SyncPendingCargosToServerWorker: Starting to sync pending cargos")
            val unsyncedCargos = roadRepository.getUnsyncedCargos()
            
            if (unsyncedCargos.isEmpty()) {
                Timber.d("SyncPendingCargosToServerWorker: No pending cargos to sync")
                return Result.success()
            }
            
            Timber.d("SyncPendingCargosToServerWorker: Found ${unsyncedCargos.size} pending cargos")
            
            var successCount = 0
            var failureCount = 0
            
            unsyncedCargos.forEach { cargo ->
                try {
                    roadRepository.syncCargo(cargo.barcode)
                    successCount++
                    Timber.d("SyncPendingCargosToServerWorker: Successfully synced cargo ${cargo.barcode}")
                } catch (e: Exception) {
                    failureCount++
                    Timber.e(e, "SyncPendingCargosToServerWorker: Failed to sync cargo ${cargo.barcode}")
                    // Continue with other cargos even if one fails
                }
            }
            
            Timber.d("SyncPendingCargosToServerWorker: Completed syncing pending cargos - Success: $successCount, Failed: $failureCount")
            // Return success even if some items failed - they will be retried in next sync
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "SyncPendingCargosToServerWorker: Critical error during sync")
            // Only retry on critical errors that prevent the entire sync from running
            if (runAttemptCount >= 3) {
                Timber.e("SyncPendingCargosToServerWorker: Max retry attempts reached for critical error")
                return Result.failure()
            }
            Result.retry()
        }
    }
}

