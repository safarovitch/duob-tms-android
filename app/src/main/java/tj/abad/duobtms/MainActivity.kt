package tj.abad.duobtms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.AndroidEntryPoint
import tj.abad.duobtms.ui.MainContainer
import tj.abad.duobtms.work.workers.SyncConstantsWorker


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MainContainer(viewModel = hiltViewModel())
            val c = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).setRequiresBatteryNotLow(true).build()
            val request = OneTimeWorkRequestBuilder<SyncConstantsWorker>().setConstraints(c).build()
            WorkManager.getInstance(this).enqueue(request)
        }
    }
}

//@Composable
//fun Greeting(viewModel: BaseViewModel, moveToLogin: (screen: NavScreens) -> Unit, name: String) {
//    val isLoggedIn  = viewModel.isLoggedIn.observeAsState()
//
//    val list: List<Warehouse> by viewModel.warehouseList.observeAsState(listOf())
//    viewModel.checkForLoggedIn()
////    viewModel.getAllWarehouses()
//    viewModel.getAllWarehousesFromDb()
//    if (isLoggedIn.value == false) {
//        moveToLogin.invoke(NavScreens.MAIN)
//    }
//
//    Timber.d("============>>>>>>>>>>++++++++++++++")
////    Timber.d(list[0].name)
//    Text(text = "Hello $name!")
//    Button(onClick = { viewModel.logOutUser() }) {
//        Text(text = "Выйти")
//    }
//    Spacer(modifier = Modifier.padding(16.dp))
//
////    Text(list[0].name)
////    Text("${list[0].id}")
//    Column(modifier = Modifier.height(500.dp)) {
//        Text(text = "Hello $name!")
//        list.forEach { warehouse ->
//            Text("id=${warehouse.id} ${warehouse.name}")
//        }
//    }
//}

//@Preview(showBackground = true)
//@Composable
//fun DefaultPreview() {
//    DuobTMSTheme {
//        Greeting("Android")
//    }
//}