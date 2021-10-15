package tj.abad.duobtms.work.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.data.repository.RoadRepository

@HiltWorker
class SyncCargoWorker @AssistedInject constructor(
    @Assisted val context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val roadRepository: RoadRepository
) : Worker(context, workerParameters) {

    override fun doWork(): Result {
        try {
            val cargoBarcode = inputData.getString("CARGO_BARCODE")
            roadRepository.syncCargo(cargoBarcode)
        } catch (e: Exception) {
            return Result.retry()
        }
        return Result.success()
    }

    companion object {
        internal const val IDENTIFIER = "sites-worker"
    }

}