package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import tj.abad.duobtms.data.repository.ConstantRepository

@HiltWorker
class SyncConstantsWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val constantRepository: ConstantRepository
) : CoroutineWorker(context, workerParameters) {

    companion object {
        internal const val IDENTIFIER = "sites-worker"
        private const val MAX_RETRY_ATTEMPTS = 5
    }

    override suspend fun doWork(): Result {
        return try {
            Timber.d("SyncConstantsWorker: Starting to sync constants from server")
            constantRepository.syncConstants()
            Timber.d("SyncConstantsWorker: Successfully synced constants from server")
            Result.success()
        } catch (e: Exception) {
            val runAttemptCount = runAttemptCount
            Timber.e(e, "SyncConstantsWorker: Failed to sync constants from server (attempt $runAttemptCount)")
            
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) {
                Timber.e("SyncConstantsWorker: Max retry attempts reached, failing permanently")
                return Result.failure()
            }
            
            Result.retry()
        }
    }

}