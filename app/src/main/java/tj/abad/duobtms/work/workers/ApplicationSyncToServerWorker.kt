package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import tj.abad.duobtms.data.repository.ApplicationRepository

@HiltWorker
class ApplicationSyncToServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val applicationRepository: ApplicationRepository
) : Worker(context, workerParameters) {

    override fun doWork(): Result {
        try {
            val applicationId = inputData.getString("APPLICATION_ID")
            val isUpdating = inputData.getBoolean("IS_UPDATING", false)
            applicationRepository.syncApplication(applicationId, isUpdating)
        } catch (e: Exception) {
            return Result.retry()
        }
        return Result.success()
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }

}