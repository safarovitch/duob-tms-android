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
class SyncIncomeCargoWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val roadRepository: RoadRepository
) : CoroutineWorker(context, workerParameters) {

    companion object {
        private const val MAX_RETRY_ATTEMPTS = 5
    }

    override suspend fun doWork(): Result {
        return try {
            val id = inputData.getString("id")
            
            if (id.isNullOrEmpty()) {
                Timber.e("SyncIncomeCargoWorker: income cargo id is null or empty")
                return Result.failure()
            }
            
            Timber.d("SyncIncomeCargoWorker: Syncing income cargo $id")
            roadRepository.syncIncomeCargo(id)
            Timber.d("SyncIncomeCargoWorker: Successfully synced income cargo $id")
            Result.success()
        } catch (e: Exception) {
            val runAttemptCount = runAttemptCount
            Timber.e(e, "SyncIncomeCargoWorker: Failed to sync income cargo (attempt $runAttemptCount)")
            
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) {
                Timber.e("SyncIncomeCargoWorker: Max retry attempts reached, failing permanently")
                return Result.failure()
            }
            
            Result.retry()
        }
    }
}