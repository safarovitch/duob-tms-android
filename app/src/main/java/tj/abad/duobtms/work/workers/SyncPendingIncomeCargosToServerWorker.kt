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
            
            unsyncedIncomeCargos.forEach { incomeCargo ->
                try {
                    incomeRepository.syncIncomeFromLocalToServer(incomeCargo.UUID)
                    Timber.d("SyncPendingIncomeCargosToServerWorker: Successfully synced income cargo ${incomeCargo.UUID}")
                } catch (e: Exception) {
                    Timber.e(e, "SyncPendingIncomeCargosToServerWorker: Failed to sync income cargo ${incomeCargo.UUID}")
                    // Continue with other income cargos even if one fails
                }
            }
            
            Timber.d("SyncPendingIncomeCargosToServerWorker: Completed syncing pending income cargos")
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "SyncPendingIncomeCargosToServerWorker: Failed to sync pending income cargos")
            Result.retry()
        }
    }
}

