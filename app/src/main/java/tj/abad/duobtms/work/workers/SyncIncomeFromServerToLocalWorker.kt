package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import tj.abad.duobtms.data.repository.IncomeRepository
import java.util.concurrent.TimeUnit

@HiltWorker
class SyncIncomeFromServerToLocalWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    val incomeRepository: IncomeRepository
) : Worker(context, workerParameters) {

    override fun doWork(): Result {
        incomeRepository.syncIncomeFromServerToLocal()
        Timber.d("HEYOOOUUUUUU 15 minutes passed for from server to local incomes")

//        val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
//            .setRequiresBatteryNotLow(true).build()
//        val newWork = OneTimeWorkRequestBuilder<SyncIncomeFromServerToLocalWorker>().setConstraints(constraint).setInitialDelay(5, TimeUnit.SECONDS).build()
//        WorkManager.getInstance(context).enqueue(newWork)
        return Result.success()
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }

}