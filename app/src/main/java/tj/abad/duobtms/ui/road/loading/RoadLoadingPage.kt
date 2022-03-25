package tj.abad.duobtms.ui.road.loading

import android.graphics.Bitmap
import android.graphics.Color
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
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Gray
import androidx.compose.ui.graphics.Color.Companion.Green
import androidx.compose.ui.graphics.Color.Companion.LightGray
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.decode.ReadListener
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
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
    val roadCargos = remember {
        roadLoadingViewModel.getAllRoadCargos(roadId = roadId).toMutableStateList()
    }
    val openCompleteDialog = remember { mutableStateOf(false) }
    val isSuccess = remember { mutableStateOf(true) }
    val scaffoldState = rememberScaffoldState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val writer = MultiFormatWriter()

    // adding barcode scanner listener
    val barcodeReadListener = ReadListener { DecodeResult ->
        val d = roadLoadingViewModel.getIncomeCargoByBarcode(DecodeResult.text.dropLast(1))
        if (loaded.value) {
            scope.launch {
                isSuccess.value = false
                snackbarHostState.showSnackbar("Рейс уже загружен!")
            }
        } else if (d == null) {
            scope.launch {
                isSuccess.value = false
                snackbarHostState.showSnackbar("Такого груза нет в базе!")
            }
        } else {
            if (roadCargos.find { v -> v.cargoDtos[0].barcode == DecodeResult.text.dropLast(1) } == null) {
                roadCargos.add(d)
                roadLoadingViewModel.loadCargoIntoRoad(DecodeResult.text.dropLast(1), roadId)

                scope.launch {
                    isSuccess.value = true
                    snackbarHostState.showSnackbar("Успешно загружено!")
                }
            } else {

                scope.launch {
                    isSuccess.value = false
                    snackbarHostState.showSnackbar("Груз уже в рейсе!")
                }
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
                                        scope.launch {
                                            isSuccess.value = false
                                            snackbarHostState.showSnackbar("Рейс пустой!")
                                        }
                                    } else {
                                        openCompleteDialog.value = true
                                    }
                                }
                            ) {
                                Icon(imageVector = Icons.Filled.Upload, contentDescription = "Load",tint = White)
                                CompleteLoadingDialog(
                                    openDialog = openCompleteDialog,
                                    completeConfirmed = loaded
                                ) {
                                    roadLoadingViewModel.loadRoad(roadId)
                                }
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
                SnackbarHost(hostState = snackbarHostState, snackbar = {
                    Snackbar(
                        it,
                        shape = MaterialTheme.shapes.large,
                        backgroundColor = if (isSuccess.value) Gray else Red
                    )
                })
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

@Composable
fun CompleteLoadingDialog(
    openDialog: MutableState<Boolean>,
    completeConfirmed: MutableState<Boolean>,
    onClick: () -> Unit
) {
    MaterialTheme {
        Column {
            if (openDialog.value) {

                AlertDialog(
                    onDismissRequest = {
                        openDialog.value = false
                    },
                    title = {
                        Text(text = "Вы уверены что хотите завершить загрузку в рейс?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                completeConfirmed.value = true
                                onClick()
                            }) {
                            Text("Да")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                openDialog.value = false
                            }) {
                            Text("Отмена")
                        }
                    }
                )
            }
        }

    }
}