package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Worker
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
) : Worker(context, workerParameters) {

    override fun doWork(): Result {
        try {
            val applicationId = inputData.getString("APPLICATION_ID")
            applicationRepository.getNewApplications()
        } catch (e: Exception) {
            return Result.retry()
        }
        return Result.success()
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }

}