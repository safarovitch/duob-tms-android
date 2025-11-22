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
class SyncRoadFromServerWorker @AssistedInject constructor(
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
            Timber.d("SyncRoadFromServerWorker: Starting to sync roads from server")
            roadRepository.getNewRoads()
            Timber.d("SyncRoadFromServerWorker: Successfully synced roads from server")
            Result.success()
        } catch (e: Exception) {
            val runAttemptCount = runAttemptCount
            Timber.e(e, "SyncRoadFromServerWorker: Failed to sync roads from server (attempt $runAttemptCount)")
            
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) {
                Timber.e("SyncRoadFromServerWorker: Max retry attempts reached, failing permanently")
                return Result.failure()
            }
            
            Result.retry()
        }
    }

}