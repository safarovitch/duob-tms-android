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
            
            unsyncedCargos.forEach { cargo ->
                try {
                    roadRepository.syncCargo(cargo.barcode)
                    Timber.d("SyncPendingCargosToServerWorker: Successfully synced cargo ${cargo.barcode}")
                } catch (e: Exception) {
                    Timber.e(e, "SyncPendingCargosToServerWorker: Failed to sync cargo ${cargo.barcode}")
                    // Continue with other cargos even if one fails
                }
            }
            
            Timber.d("SyncPendingCargosToServerWorker: Completed syncing pending cargos")
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "SyncPendingCargosToServerWorker: Failed to sync pending cargos")
            Result.retry()
        }
    }
}

