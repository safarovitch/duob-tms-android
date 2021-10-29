package tj.abad.duobtms.ui.road.income

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.decode.ReadListener
import com.google.zxing.MultiFormatWriter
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
){
    val context = LocalContext.current
    val roadCargos = remember {
        incomeFromRoadViewModel.getAllRoadCargos(roadId = roadId).toMutableStateList()
    }
    val scaffoldState = rememberScaffoldState()
    val writer = MultiFormatWriter()

    // adding barcode scanner listener
    val barcodeReadListener = ReadListener { DecodeResult ->
        val d = getIncomeCargoFromRoadByBarcode(roadCargos, DecodeResult.text.dropLast(1))
        if (d == null) {
            Toast.makeText(context, "Такого груза нет в рейсе!", Toast.LENGTH_SHORT).show()
        } else {
                roadCargos.remove(d)
                incomeFromRoadViewModel.loadCargoIntoWarehouse(DecodeResult.text.dropLast(1))
                Toast.makeText(context, "Успешно загружено!", Toast.LENGTH_SHORT).show()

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
                        LoadCargoCard(cargo = cargo, index = index, writer = writer, hasDelete = false)

//                        Text(text = cargo.totalVolume.toString())
                    }
                }

            },
//            bottomBar = {
//                Surface(
//                    elevation = 7.dp,
//                    modifier = Modifier.fillMaxWidth() // .border(1.dp, MaterialTheme.colors.primary)
//                ) {
//
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(horizontal = 16.dp, vertical = 20.dp)
//                    ) {
////                        OutlinedButton(
////                            onClick = onBackPressed,
////                            modifier = Modifier
////                                .weight(1f)
////                                .height(48.dp)
////                        ) {
////                            Text(text = stringResource(id = R.string.to_main))
////                        }
////                        Spacer(modifier = Modifier.width(16.dp))
//                        Button(
//                            onClick = {
//
//                            },
//                            modifier = Modifier
//                                .weight(1f)
//                                .height(48.dp)
//                        ) {
//                            Text(text = stringResource(id = R.string.load_into_road))
//                        }
//                    }
//                }
//            }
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