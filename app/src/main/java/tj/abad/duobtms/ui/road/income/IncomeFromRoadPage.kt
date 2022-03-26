package tj.abad.duobtms.ui.road.income

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.decode.ReadListener
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.road.loading.LoadCargoCard
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun IncomeFromRoadPage(
    roadId: Long,
    incomeFromRoadViewModel: IncomeFromRoadViewModel,
    onBackPressed: () -> Unit
) {
    val roadCargos = remember {
        incomeFromRoadViewModel.getAllRoadCargos(roadId = roadId).toMutableStateList()
    }
    val scaffoldState = rememberScaffoldState()
    val isSuccess = remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val writer = MultiFormatWriter()

    // adding barcode scanner listener
    val barcodeReadListener = ReadListener { DecodeResult ->
        val d = getIncomeCargoFromRoadByBarcode(roadCargos, DecodeResult.text.dropLast(1))
        if (d == null) {
            scope.launch {
                isSuccess.value = false
                snackbarHostState.showSnackbar("Такого груза нет в рейсе!")
            }
        } else {
            roadCargos.remove(d)
            incomeFromRoadViewModel.loadCargoIntoWarehouse(DecodeResult.text.dropLast(1)) {
                scope.launch {
                    isSuccess.value = false
                    snackbarHostState.showSnackbar(it)
                }
            }
            scope.launch {
                isSuccess.value = true
                snackbarHostState.showSnackbar("Успешно разгружено!")
            }
        }

    }

    DisposableEffect(Unit) {
        onDispose {
            incomeFromRoadViewModel.removeScanListener(barcodeReadListener)
        }
    }

    LaunchedEffect(Unit) {
        incomeFromRoadViewModel.addScanListener(barcodeReadListener)

    }
    Surface(modifier = Modifier.supportWideScreen()) {
        Scaffold(
            scaffoldState = scaffoldState,
            topBar = {
                InsetAwareTopAppBar(
                    title = { Text("Рейс №$roadId") },
                    navigationIcon = {
                        IconButton(onClick = onBackPressed) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = stringResource(id = R.string.close)
                            )
                        }
                    }
                )
            },
            content = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    itemsIndexed(roadCargos) { index, cargo ->
                        LoadCargoCard(
                            cargo = cargo,
                            index = index,
                            writer = writer,
                            hasDelete = false
                        )
                    }
                }
                SnackbarHost(hostState = snackbarHostState, snackbar = {
                    Snackbar(
                        it,
                        shape = MaterialTheme.shapes.large,
                        backgroundColor = if (isSuccess.value) Color.Gray else Color.Red
                    )
                })

            }
        )
    }
}

fun getIncomeCargoFromRoadByBarcode(cargos: List<IncomeCargo>, barcode: String): IncomeCargo? {
    var ic: IncomeCargo? = null
    cargos.forEach { v ->
        v.cargoDtos.forEach { c ->
            if (c.barcode == barcode) {
                ic = v
            }
        }
    }
    return ic
}