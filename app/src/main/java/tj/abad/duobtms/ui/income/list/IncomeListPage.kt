package tj.abad.duobtms.ui.income.list

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.decode.ReadListener
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun IncomeListPage(
    addNewIncome: () -> Unit,
    navigateToCargo: (String) -> Unit,
    listViewModel: IncomeListViewModel,
    openDrawer: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState()
) {
    val readListener = ReadListener { DecodeResult ->
        navigateToCargo(DecodeResult.text.dropLast(1))
    }

    val cargoList by listViewModel.incomeCargoList.observeAsState()

    val writer = MultiFormatWriter()

    // adding barcode scanner listener

    DisposableEffect(Unit) {
        onDispose {
            listViewModel.removeScanListener(readListener)
        }
    }
    LaunchedEffect(Unit) {
        listViewModel.addScanListener(readListener)
        listViewModel.getAllIncomeCargos()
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    items(cargoList!!) { cargo ->
                        IncomeCargoCard(cargo = cargo, writer = writer) {
                            navigateToCargo(it)
                        }
                    }
                }

            },
            floatingActionButton = {
                FloatingActionButton(onClick = addNewIncome, backgroundColor = MaterialTheme.colors.primary) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(id = R.string.add_income),
                        tint = White
                    )
                }
            }
        )
    }
}

@Composable
fun IncomeCargoCard(cargo: IncomeCargo, writer: MultiFormatWriter, onClick: (String) -> Unit) {
    Column {
        cargo.cargoDtos.forEach { dto ->
            Card(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .fillMaxWidth()
                    .clickable { onClick(dto.barcode) },
                elevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    val bm = writer.encode(dto.barcode, BarcodeFormat.CODE_128, 196, 48)
                    val imageBitmap = Bitmap.createBitmap(196, 48, Bitmap.Config.ARGB_8888)

                    for (i in 0 until 196) { //width
                        for (j in 0 until 48) { //height
                            imageBitmap.setPixel(i, j, if (bm[i, j]) Color.BLACK else Color.WHITE)
                        }
                    }
                    val backgroundColor = if (MaterialTheme.colors.isLight) {
                        MaterialTheme.colors.onSurface.copy(alpha = 0.04f)
                    } else {
                        MaterialTheme.colors.onSurface.copy(alpha = 0.06f)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(
                                color = backgroundColor,
                                shape = MaterialTheme.shapes.small
                            )
                    ) {
                        Text(
                            text = cargo.clientDto?.code ?: "code",
                            style = MaterialTheme.typography.h5,
                            modifier = Modifier
                                .padding(vertical = 4.dp, horizontal = 8.dp)
                        )
                    }
                    Column(
                        modifier = Modifier,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(imageBitmap.asImageBitmap(), dto.barcode)
                        Text(text = dto.barcode, fontSize = 7.sp)
                    }
                }
            }
        }
    }
}