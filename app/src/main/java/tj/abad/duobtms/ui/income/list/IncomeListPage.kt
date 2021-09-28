package tj.abad.duobtms.ui.income.list

import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.android.decode.ReadListener
import tj.abad.duobtms.R
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun IncomeListPage(
    listViewModel: IncomeListViewModel,
    openDrawer: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState()
) {
    val text1 = remember {
        mutableStateOf("Almost1")
    }
    val readListener = ReadListener { DecodeResult ->
        text1.value = DecodeResult.text
    }

    // adding barcode scanner listener
    listViewModel.addScanListener(readListener)
    DisposableEffect(Unit) {
        onDispose {
            listViewModel.removeScanListener(readListener)
        }
    }
    Surface(modifier = Modifier.supportWideScreen()) {
        Scaffold(
            scaffoldState = scaffoldState,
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
//                Text(text = "Здесь будет список оформленных грузов")
                Text(text = text1.value)
                Button(onClick = { listViewModel.printBinder() }) {
                    Text(text = "Print")
                }

            }
        )
    }
}