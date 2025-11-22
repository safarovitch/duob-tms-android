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
class SyncCargoWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val roadRepository: RoadRepository
) : CoroutineWorker(context, workerParameters) {

    companion object {
        internal const val IDENTIFIER = "sites-worker"
        private const val MAX_RETRY_ATTEMPTS = 5
    }

    override suspend fun doWork(): Result {
        return try {
            val cargoBarcode = inputData.getString("CARGO_BARCODE")
            
            if (cargoBarcode == null) {
                Timber.e("SyncCargoWorker: cargoBarcode is null")
                return Result.failure()
            }
            
            Timber.d("SyncCargoWorker: Syncing cargo with barcode $cargoBarcode")
            roadRepository.syncCargo(cargoBarcode)
            Timber.d("SyncCargoWorker: Successfully synced cargo $cargoBarcode")
            Result.success()
        } catch (e: Exception) {
            val runAttemptCount = runAttemptCount
            Timber.e(e, "SyncCargoWorker: Failed to sync cargo (attempt $runAttemptCount)")
            
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) {
                Timber.e("SyncCargoWorker: Max retry attempts reached, failing permanently")
                return Result.failure()
            }
            
            Result.retry()
        }
    }
}