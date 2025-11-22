package tj.abad.duobtms.ui.road.loading

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Gray
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.decode.ReadListener
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.theme.primaryColor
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
    val openCompleteDialog = remember { mutableStateOf(false) }
    val isSuccess = remember { mutableStateOf(true) }
    val scaffoldState = rememberScaffoldState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusMng = LocalFocusManager.current
    val manualCargoSearchText = remember {
        mutableStateOf("")
    }

    val isEmptyIncomeCargo by roadLoadingViewModel.isEmptyIncomeCargo.observeAsState()
    val isLoadingSuccess by roadLoadingViewModel.isLoadingSuccess.observeAsState()
    val isRoadHasIncomeCargo by roadLoadingViewModel.isRoadHasIncomeCargo.observeAsState()
    val loadedCargos by roadLoadingViewModel.loadedCargos.observeAsState(initial = listOf())
    val writer = remember { MultiFormatWriter() }

    // Load cargos when page opens
    LaunchedEffect(roadId) {
        roadLoadingViewModel.refreshLoadedCargos(roadId)
    }

    // adding barcode scanner listener
    val barcodeReadListener = ReadListener { DecodeResult ->
        roadLoadingViewModel.getIncomeCargoByBarcode(DecodeResult.text.dropLast(1), roadId) {
            scope.launch {
                isSuccess.value = false
                snackbarHostState.showSnackbar(it)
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
                                    openCompleteDialog.value = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Upload,
                                    contentDescription = "Load",
                                    tint = White
                                )
                                CompleteLoadingDialog(
                                    openDialog = openCompleteDialog,
                                    completeConfirmed = loaded
                                ) {
                                    roadLoadingViewModel.loadRoad(
                                        roadId = roadId,
                                        onError = {
                                            scope.launch {
                                                isSuccess.value = false
                                                snackbarHostState.showSnackbar(it)
                                            }
                                        },
                                        onSuccess = {
                                            loaded.value = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
            },
            content = {
                Column(
                    modifier = Modifier
                        .fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = manualCargoSearchText.value,
                        onValueChange = {
                            manualCargoSearchText.value = it
                        },
                        label = { Text(text = "Загрузка по Штрих-коду") },
                        placeholder = { Text(text = "Введите код") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 48.dp),
                        trailingIcon = {
                            IconButton(onClick = {
                                roadLoadingViewModel.getIncomeCargoByBarcode(
                                    manualCargoSearchText.value,
                                    roadId
                                ) {
                                    scope.launch {
                                        isSuccess.value = false
                                        snackbarHostState.showSnackbar(it)
                                    }
                                }
                                focusMng.clearFocus()
                            }) {
                                Text(text = "OK", color = primaryColor)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        keyboardActions = KeyboardActions(onAny = {
                            roadLoadingViewModel.getIncomeCargoByBarcode(
                                manualCargoSearchText.value,
                                roadId
                            ) {
                                scope.launch {
                                    isSuccess.value = false
                                    snackbarHostState.showSnackbar(it)
                                }
                            }
                            focusMng.clearFocus()
                        })
                    )
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = stringResource(id = R.string.income_cargo),
                        tint = androidx.compose.ui.graphics.Color.Blue,
                        modifier = Modifier.size(80.dp)
                    )
                    Text(
                        text = "Сканируйте штрирх-код для",
                        color = androidx.compose.ui.graphics.Color.Blue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 0.dp)
                    )
                    Text(
                        text = "загрузки вручную!",
                        color = androidx.compose.ui.graphics.Color.Blue,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    
                    // Display list of loaded cargos
                    if (loadedCargos.isNotEmpty()) {
                        Text(
                            text = "Загруженные грузы (${loadedCargos.size}):",
                            style = MaterialTheme.typography.subtitle1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(loadedCargos) { index, cargo ->
                                LoadCargoCard(
                                    cargo = cargo,
                                    index = index,
                                    writer = writer,
                                    hasDelete = false
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                if (isEmptyIncomeCargo!!) {
                    scope.launch {
                        isSuccess.value = false
                        snackbarHostState.showSnackbar("Такого груза нет в базе!")
                    }
                    roadLoadingViewModel.isEmptyIncomeCargo.postValue(false)
                }

                if (isLoadingSuccess!!) {
                    scope.launch {
                        isSuccess.value = true
                        snackbarHostState.showSnackbar("Успешно загружено!")
                    }
                    roadLoadingViewModel.isLoadingSuccess.postValue(false)
                    manualCargoSearchText.value = ""
                }

                if (isRoadHasIncomeCargo!!) {
                    scope.launch {
                        isSuccess.value = false
                        snackbarHostState.showSnackbar("Груз уже в рейсе!")
                    }
                    roadLoadingViewModel.isRoadHasIncomeCargo.postValue(false)
                }

                if (loaded.value) {
                    scope.launch {
                        isSuccess.value = true
                        snackbarHostState.showSnackbar("Рейс успешно загружен!")
                        onBackPressed()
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
    if (cargo.cargoDtos.isEmpty()) {
        // Don't render if no cargo DTOs
        return@LoadCargoCard
    }
    
    val firstCargo = cargo.cargoDtos[0]
    val barcode = firstCargo.barcode
    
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
            val barcodeBitmap = remember(barcode) {
                try {
                    val bm = writer.encode(barcode, BarcodeFormat.CODE_128, 196, 48)
                    val imageBitmap = Bitmap.createBitmap(196, 48, Bitmap.Config.ARGB_8888)
                    for (i in 0 until 196) { //width
                        for (j in 0 until 48) { //height
                            imageBitmap.setPixel(i, j, if (bm[i, j]) Color.BLACK else Color.WHITE)
                        }
                    }
                    imageBitmap.asImageBitmap()
                } catch (e: Exception) {
                    null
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
                if (barcodeBitmap != null) {
                    Image(barcodeBitmap, barcode)
                }
                Text(text = barcode, fontSize = 7.sp)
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
                                completeConfirmed.value = false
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