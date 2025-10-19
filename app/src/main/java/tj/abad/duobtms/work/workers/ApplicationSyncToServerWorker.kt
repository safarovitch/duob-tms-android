package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import tj.abad.duobtms.data.repository.ApplicationRepository

@HiltWorker
class ApplicationSyncToServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val applicationRepository: ApplicationRepository
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        return try {
            val applicationId = inputData.getString("APPLICATION_ID")
            val isUpdating = inputData.getBoolean("IS_UPDATING", false)
            applicationRepository.syncApplication(applicationId, isUpdating)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}