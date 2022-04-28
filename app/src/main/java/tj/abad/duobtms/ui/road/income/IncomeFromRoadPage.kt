package tj.abad.duobtms.ui.road.income

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.android.decode.ReadListener
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
import tj.abad.duobtms.R
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.theme.primaryColor
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun IncomeFromRoadPage(
    roadId: Long,
    incomeFromRoadViewModel: IncomeFromRoadViewModel,
    onBackPressed: () -> Unit
) {
    val scaffoldState = rememberScaffoldState()
    val isSuccess = remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val focusMng = LocalFocusManager.current

    val cargoListCount by incomeFromRoadViewModel.cargoListCount.observeAsState()
    val cargoListWeight by incomeFromRoadViewModel.cargoListWeight.observeAsState()
    val cargoListVolume by incomeFromRoadViewModel.cargoListVolume.observeAsState()
    val manualCargoSearchText = remember {
        mutableStateOf("")
    }

    val isLoadingSuccess by incomeFromRoadViewModel.isLoadingSuccess.observeAsState()
    val isRoadHasNotIncomeCargo by incomeFromRoadViewModel.isRoadHasNotIncomeCargo.observeAsState()

    // adding barcode scanner listener
    val barcodeReadListener = ReadListener { DecodeResult ->
        incomeFromRoadViewModel.loadCargoIntoWarehouse(DecodeResult.text.dropLast(1)) {
            scope.launch {
                isSuccess.value = false
                snackbarHostState.showSnackbar(it)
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
        incomeFromRoadViewModel.getAllRoadCargos(roadId)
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
                Column(
                    modifier = Modifier
                        .fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = manualCargoSearchText.value,
                        onValueChange = {
                            manualCargoSearchText.value = it
                        },
                        label = { Text(text = "Приход по Штрих-коду") },
                        placeholder = { Text(text = "Введите код") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 48.dp),
                        trailingIcon = {
                            IconButton(onClick = {
                                incomeFromRoadViewModel.loadCargoIntoWarehouse(
                                    manualCargoSearchText.value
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
                            incomeFromRoadViewModel.loadCargoIntoWarehouse(
                                manualCargoSearchText.value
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
                        tint = Color.Blue,
                        modifier = Modifier.size(80.dp)
                    )
                    Text(
                        text = "Сканируйте штрирх-код для",
                        color = Color.Blue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 0.dp)
                    )
                    Text(
                        text = "прихода вручную!",
                        color = Color.Blue,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
//                    Text(
//                        text = "Количество грузов в рейсе: $cargoListCount",
//                        modifier = Modifier.padding(top = 10.dp), fontWeight = FontWeight.Bold
//                    )
//                    Text(
//                        text = "Объём: $cargoListVolume м³",
//                        modifier = Modifier.padding(horizontal = 10.dp),
//                        fontWeight = FontWeight.Bold
//                    )
//                    Text(
//                        text = "Вес: $cargoListWeight кг",
//                        modifier = Modifier.padding(horizontal = 10.dp),
//                        fontWeight = FontWeight.Bold
//                    )


                }

//                if (isEmptyIncomeCargo!!) {
//                    scope.launch {
//                        isSuccess.value = false
//                        snackbarHostState.showSnackbar("Такого груза нет в рейсе!")
//                    }
//                    incomeFromRoadViewModel.isEmptyIncomeCargo.postValue(false)
//                }

                if (isLoadingSuccess!!) {
                    scope.launch {
                        isSuccess.value = true
                        snackbarHostState.showSnackbar("Успешно загружено!")
                    }
                    incomeFromRoadViewModel.isLoadingSuccess.postValue(false)
                    manualCargoSearchText.value = ""
                }

                if (isRoadHasNotIncomeCargo!!) {
                    scope.launch {
                        isSuccess.value = false
                        snackbarHostState.showSnackbar("Такого груза нет в рейсе!")
                    }
                    incomeFromRoadViewModel.isRoadHasNotIncomeCargo.postValue(false)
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

