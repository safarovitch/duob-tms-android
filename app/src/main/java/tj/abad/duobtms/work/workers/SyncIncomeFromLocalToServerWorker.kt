package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import tj.abad.duobtms.data.repository.IncomeRepository

@HiltWorker
class SyncIncomeFromLocalToServerWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    val incomeRepository: IncomeRepository
) : Worker(context, workerParameters) {

    override fun doWork(): Result {
        try {
            val incomeId = inputData.getString("INCOME_ID")
            incomeRepository.syncIncomeFromLocalToServer(incomeId ?: "")
        } catch (e: Exception) {
            return Result.retry()
        }
        return Result.success()
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }

}