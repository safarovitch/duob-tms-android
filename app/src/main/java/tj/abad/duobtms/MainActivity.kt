package tj.abad.duobtms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.insets.ProvideWindowInsets
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import tj.abad.duobtms.data.remote.model.Warehouse
import tj.abad.duobtms.ui.MainContainer
import tj.abad.duobtms.ui.login.LoginPage
import tj.abad.duobtms.ui.theme.DuobTMSTheme
import tj.abad.duobtms.utils.LocalBackDispatcher
import androidx.lifecycle.ViewModelProvider
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkRequest
import tj.abad.duobtms.work.Work
import tj.abad.duobtms.work.workers.ConstantsWorker


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MainContainer(viewModel = hiltViewModel())
            val x = OneTimeWorkRequest.Builder(ConstantsWorker::class.java).build()
            WorkManager.getInstance(this).enqueue(x)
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