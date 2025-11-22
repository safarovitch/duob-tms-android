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
class SyncIncomeCargoFromServerToLocalWorker @AssistedInject constructor(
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
            Timber.d("SyncIncomeCargoFromServerToLocalWorker: Starting to sync income cargos from server")
            incomeRepository.syncIncomeCargoFromServerToLocal()
            Timber.d("SyncIncomeCargoFromServerToLocalWorker: Successfully synced income cargos from server")
            Result.success()
        } catch (e: Exception) {
            val runAttemptCount = runAttemptCount
            Timber.e(e, "SyncIncomeCargoFromServerToLocalWorker: Failed to sync income cargos from server (attempt $runAttemptCount)")
            
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) {
                Timber.e("SyncIncomeCargoFromServerToLocalWorker: Max retry attempts reached, failing permanently")
                return Result.failure()
            }
            
            Result.retry()
        }
    }

}