package tj.abad.duobtms.ui.road.loading

import android.graphics.Bitmap
import android.graphics.Color
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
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
fun RoadLoadingPage(
    roadId: Long,
    roadLoadingViewModel: RoadLoadingViewModel,
    onBackPressed: () -> Unit
) {
    val loaded = remember {
            mutableStateOf(false)
    }
    val context = LocalContext.current
    val roadCargos = remember {
        roadLoadingViewModel.getAllRoadCargos(roadId = roadId).toMutableStateList()
    }
    val scaffoldState = rememberScaffoldState()
    val writer = MultiFormatWriter()

    // adding barcode scanner listener
    val barcodeReadListener = ReadListener { DecodeResult ->
        val d = roadLoadingViewModel.getIncomeCargoByBarcode(DecodeResult.text.dropLast(1))
        if (loaded.value) {
            Toast.makeText(context, "Рейс уже загружен!", Toast.LENGTH_SHORT).show()
        } else if (d == null) {
            Toast.makeText(context, "Такого груза нет в базе!", Toast.LENGTH_SHORT).show()
        } else {
            if (roadCargos.find { v -> v.cargoDtos[0].barcode == DecodeResult.text.dropLast(1) } == null) {
                roadCargos.add(d)
                roadLoadingViewModel.loadCargoIntoRoad(DecodeResult.text.dropLast(1), roadId)
                Toast.makeText(context, "Успешно загружено!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Груз уже в рейсе!", Toast.LENGTH_SHORT).show()
            }
        }

    }

    DisposableEffect(Unit) {
        onDispose {
            roadLoadingViewModel.removeScanListener(barcodeReadListener)
        }
    }

    LaunchedEffect(Unit) {
        roadLoadingViewModel.addScanListener(barcodeReadListener)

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
                    },
                    actions = {
                        if (!loaded.value) {
                            IconButton(
                                onClick = {
                                    if (roadCargos.isEmpty()) {
                                        Toast.makeText(context, "Рейс пустой!", Toast.LENGTH_SHORT)
                                            .show()
                                    } else {
                                        roadLoadingViewModel.loadRoad(roadId);
                                        loaded.value = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Upload, contentDescription = "Load")
                            }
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

            },
            bottomBar = {
                Surface(
                    elevation = 7.dp,
                    modifier = Modifier.fillMaxWidth() // .border(1.dp, MaterialTheme.colors.primary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        if (!loaded.value) {
                            Button(
                                onClick = {
                                    if (roadCargos.isEmpty()) {
                                        Toast.makeText(context, "Рейс пустой!", Toast.LENGTH_SHORT)
                                            .show()
                                    } else {
                                        roadLoadingViewModel.loadRoad(roadId);
                                        loaded.value = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(text = stringResource(id = R.string.load_into_road))
                            }
                        } else {
                            Text(
                                text = stringResource(id = R.string.road_loaded),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun LoadCargoCard(
    cargo: IncomeCargo,
    index: Int,
    writer: MultiFormatWriter,
    hasDelete: Boolean,
    onDelete: (IncomeCargo) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth()
            .clickable { },
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            val bm = writer.encode(cargo.cargoDtos[0].barcode, BarcodeFormat.CODE_128, 196, 48)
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
            Text(text = (index + 1).toString())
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
            Column(modifier = Modifier, horizontalAlignment = Alignment.CenterHorizontally) {
                Image(imageBitmap.asImageBitmap(), cargo.cargoDtos[0].barcode)
                Text(text = cargo.cargoDtos[0].barcode, fontSize = 7.sp)
            }
            if (hasDelete) {
                IconButton(onClick = { onDelete(cargo) }) {
                    Icon(imageVector = Icons.Outlined.Delete, contentDescription = "")
                }
            }
        }
    }

}