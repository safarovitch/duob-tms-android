package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import tj.abad.duobtms.data.repository.IncomeRepository
import javax.inject.Inject

@HiltWorker
class ConstantsWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val incomeRepository: IncomeRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        withContext(Dispatchers.IO) {
            print("YES I AM HERE")
//            siteRepository.fetchSitesIfNecessary()
            Result.success()
        }
    } catch (ex: Exception) {
        Timber.e(ex, "Failed to sync sites")
        Result.failure()
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }
}