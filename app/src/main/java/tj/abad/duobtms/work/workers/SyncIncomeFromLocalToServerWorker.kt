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
class SyncIncomeFromLocalToServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    val incomeRepository: IncomeRepository
) : CoroutineWorker(context, workerParameters) {

    companion object {
        internal const val IDENTIFIER = "sites-worker"
        private const val MAX_RETRY_ATTEMPTS = 5
    }

    override suspend fun doWork(): Result {
        return try {
            val incomeId = inputData.getString("INCOME_ID")
            
            if (incomeId.isNullOrEmpty()) {
                Timber.e("SyncIncomeFromLocalToServerWorker: incomeId is null or empty")
                return Result.failure()
            }
            
            Timber.d("SyncIncomeFromLocalToServerWorker: Syncing income cargo $incomeId")
            incomeRepository.syncIncomeFromLocalToServer(incomeId)
            Timber.d("SyncIncomeFromLocalToServerWorker: Successfully synced income cargo $incomeId")
            Result.success()
        } catch (e: Exception) {
            val runAttemptCount = runAttemptCount
            Timber.e(e, "SyncIncomeFromLocalToServerWorker: Failed to sync income cargo (attempt $runAttemptCount)")
            
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) {
                Timber.e("SyncIncomeFromLocalToServerWorker: Max retry attempts reached, failing permanently")
                return Result.failure()
            }
            
            Result.retry()
        }
    }
}