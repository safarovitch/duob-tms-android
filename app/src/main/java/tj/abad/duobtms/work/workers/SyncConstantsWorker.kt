package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import tj.abad.duobtms.data.repository.ConstantRepository
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.work.Work

@HiltWorker
class SyncConstantsWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val constantRepository: ConstantRepository
) : Worker(context, workerParameters) {

    override fun doWork(): Result {
        Timber.d("HEYOOOUUUUUU 15 minutes passed for constants")
        constantRepository.syncConstants()
        return Result.success()
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }

}