package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import tj.abad.duobtms.data.repository.ApplicationRepository
import tj.abad.duobtms.data.repository.RoadRepository

@HiltWorker
class ApplicationSyncFromServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val applicationRepository: ApplicationRepository
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        return try {
            applicationRepository.getNewApplications()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }

}