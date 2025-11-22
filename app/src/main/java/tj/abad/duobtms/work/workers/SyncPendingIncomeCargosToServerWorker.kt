package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import tj.abad.duobtms.data.repository.IncomeRepository

@HiltWorker
class SyncPendingIncomeCargosToServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val incomeRepository: IncomeRepository
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        return try {
            Timber.d("SyncPendingIncomeCargosToServerWorker: Starting to sync pending income cargos")
            val unsyncedIncomeCargos = incomeRepository.getUnsyncedIncomeCargos()
            
            if (unsyncedIncomeCargos.isEmpty()) {
                Timber.d("SyncPendingIncomeCargosToServerWorker: No pending income cargos to sync")
                return Result.success()
            }
            
            Timber.d("SyncPendingIncomeCargosToServerWorker: Found ${unsyncedIncomeCargos.size} pending income cargos")
            
            var successCount = 0
            var failureCount = 0
            
            unsyncedIncomeCargos.forEach { incomeCargo ->
                try {
                    incomeRepository.syncIncomeFromLocalToServer(incomeCargo.UUID)
                    successCount++
                    Timber.d("SyncPendingIncomeCargosToServerWorker: Successfully synced income cargo ${incomeCargo.UUID}")
                } catch (e: Exception) {
                    failureCount++
                    Timber.e(e, "SyncPendingIncomeCargosToServerWorker: Failed to sync income cargo ${incomeCargo.UUID}")
                    // Continue with other income cargos even if one fails
                }
            }
            
            Timber.d("SyncPendingIncomeCargosToServerWorker: Completed syncing pending income cargos - Success: $successCount, Failed: $failureCount")
            // Return success even if some items failed - they will be retried in next sync
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "SyncPendingIncomeCargosToServerWorker: Critical error during sync")
            // Only retry on critical errors that prevent the entire sync from running
            if (runAttemptCount >= 3) {
                Timber.e("SyncPendingIncomeCargosToServerWorker: Max retry attempts reached for critical error")
                return Result.failure()
            }
            Result.retry()
        }
    }
}

