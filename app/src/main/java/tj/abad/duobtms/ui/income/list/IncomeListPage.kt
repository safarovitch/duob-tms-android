package tj.abad.duobtms.ui.income.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ScaffoldState
import androidx.compose.material.Text
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import timber.log.Timber
import tj.abad.duobtms.data.remote.model.Warehouse

@Composable
fun IncomeListPage(
    listViewModel: IncomeListViewModel,
//    moveToLogin: () -> Unit,
    openDrawer: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState()
) {
    val isLoggedIn = listViewModel.isLoggedIn.observeAsState()

    val list: List<Warehouse> by listViewModel.warehouseList.observeAsState(listOf())
//    viewModel.checkForLoggedIn()
//    viewModel.getAllWarehouses()
//    viewModel.getAllWarehousesFromDb()
//    if (isLoggedIn.value == false) {
//        moveToLogin.invoke(NavScreens.MAIN)
//    }

    Timber.d("============>>>>>>>>>>++++++++++++++")
//    Timber.d(list[0].name)
    Column {
        Spacer(modifier = Modifier.height(96.dp))
//        Button(onClick = { viewModel.logOutUser() }) {
//            Text(text = "Выйти")
//        }
        Text(text = "Heey gays!")
    }
    Spacer(modifier = Modifier.padding(16.dp))

//    Text(list[0].name)
//    Text("${list[0].id}")
    Column(modifier = Modifier.height(500.dp)) {
        list.forEach { warehouse ->
            Text("id=${warehouse.id} ${warehouse.name}")
        }
    }
}