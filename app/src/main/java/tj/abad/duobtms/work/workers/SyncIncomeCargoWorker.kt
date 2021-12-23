package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import tj.abad.duobtms.data.repository.RoadRepository

@HiltWorker
class SyncIncomeCargoWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val roadRepository: RoadRepository
) : Worker(context, workerParameters) {

    override fun doWork(): Result {
        try {
            val id = inputData.getString("id")
            roadRepository.syncIncomeCargo(id)
        } catch (e: Exception) {
            return Result.retry()
        }
        return Result.success()
    }
}