package tj.abad.duobtms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.work.*
import dagger.hilt.android.AndroidEntryPoint
import tj.abad.duobtms.ui.MainContainer
import tj.abad.duobtms.work.workers.SyncConstantsWorker
import java.util.concurrent.TimeUnit


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MainContainer(viewModel = hiltViewModel())
            val c = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).setRequiresBatteryNotLow(true).build()
            val request = PeriodicWorkRequestBuilder<SyncConstantsWorker>(15, TimeUnit.MINUTES).setConstraints(c).build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork("constants", ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}