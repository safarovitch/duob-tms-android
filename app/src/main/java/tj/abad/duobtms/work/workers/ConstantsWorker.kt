package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.work.Work

@HiltWorker
class ConstantsWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    val incomeRepository: IncomeRepository
) : Worker(context, workerParameters) {

    override fun doWork(): Result {
//        incomeRepository.getClients()
//        val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
//            .setRequiresBatteryNotLow(true).build()
//        val newWork = OneTimeWorkRequestBuilder<ConstantsWorker>().setConstraints(constraint).build()
//        WorkManager.getInstance(context).enqueue(newWork)
        return Result.success()
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }

}