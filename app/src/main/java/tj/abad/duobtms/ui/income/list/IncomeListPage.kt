package tj.abad.duobtms.ui.income.list

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import timber.log.Timber
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.Warehouse
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.income.survey.Question
import tj.abad.duobtms.utils.supportWideScreen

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

    Surface(modifier = Modifier.supportWideScreen()) {
        Scaffold(
            topBar = {
                InsetAwareTopAppBar(
                    title = { Text(stringResource(id = R.string.income_cargo_list)) },
                    navigationIcon = {
                        IconButton(onClick = openDrawer) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = stringResource(id = R.string.close)
                            )
                        }
                    }
                )
            },
            content = { innerPadding ->
                Text(text = "Здесь будет список оформленных грузов")

            }
        )
    }
}