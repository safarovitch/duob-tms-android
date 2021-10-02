package tj.abad.duobtms.ui.income.list

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.decode.ReadListener
import tj.abad.duobtms.R
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.bottomsheet.BtPrinterViewModel
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun IncomeListPage(
    listViewModel: IncomeListViewModel,
    btPrinterViewModel: BtPrinterViewModel,
    openDrawer: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState(),
    openSheet: () -> Unit) {
    val context = LocalContext.current
    var text1 by remember {
        mutableStateOf("Almost1")
    }
    val readListener = ReadListener { DecodeResult ->
        text1 = DecodeResult.text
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
            content = {
                Column {
                    Text(text = text1)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = openSheet ) {
                        Text(text = "openSheet")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        if (btPrinterViewModel.binder.isConnected) {
                            btPrinterViewModel.printBarcode(context, text1.dropLast(2) + text1.dropLast(2) + text1.dropLast(2)) // prints an empty label
                        } else {
                            openSheet()
                            Toast.makeText(context,"Принтер не соединен!",Toast.LENGTH_SHORT).show()
                        }

                    }) {
                        Text(text = "Print")
                    }
                }

            }
        )
    }
}