package tj.abad.duobtms.ui.income.cargo

import android.graphics.Bitmap
import android.graphics.Color
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.android.decode.ReadListener
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.CargoStatus
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.bottomsheet.*
import tj.abad.duobtms.ui.income.list.IncomeListViewModel
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun CargoPage(
    barcode: String,
    navigateToCargo: (String) -> Unit, // for navigating to edit cargo
    listViewModel: IncomeListViewModel,
    btPrinterViewModel: BtPrinterViewModel,
    onBackPressed: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState(),
    openSheet: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val incomeCargo = remember {
        mutableStateOf<IncomeCargo?>(null)
    }
    val cargo = remember {
        mutableStateOf<Cargo?>(null)
    }
    
    LaunchedEffect(barcode) {
        incomeCargo.value = listViewModel.getIncomeCargoByBarcode(barcode)
        cargo.value = listViewModel.getCargoByBarcode(barcode)
    }
    val isSuccess = remember { mutableStateOf(true) }
    val snackbarHostState = remember { SnackbarHostState() }
    val warehouseId by listViewModel.warehouseId.observeAsState()
    val printCount = remember { mutableStateOf(TextFieldValue()) }
    val printConfirmed = remember { mutableStateOf(false) }
    val returnConfirmed = remember { mutableStateOf(false) }
    val deleteConfirmed = remember { mutableStateOf(false) }
    val movementConfirmed = remember { mutableStateOf(false) }
    val writer = MultiFormatWriter()
    val expandDropDown = remember { mutableStateOf(false) }
    val openPrinterDialog = remember { mutableStateOf(false) }
    val openReturnDialog = remember { mutableStateOf(false) }
    val openDeleteDialog = remember { mutableStateOf(false) }
    val openMovementDialog = remember { mutableStateOf(false) }

    val readListener = ReadListener { DecodeResult ->
        scope.launch {
            val ic = listViewModel.getIncomeCargoByBarcode(DecodeResult.text.dropLast(1))
            if (ic != null) {
                incomeCargo.value = ic
                cargo.value = listViewModel.getCargoByBarcode(DecodeResult.text.dropLast(1))
            } else {
                isSuccess.value = false
                snackbarHostState.showSnackbar("Данного груза нет в базе, возможно удален или возвращен!")
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            listViewModel.removeScanListener(readListener)
        }
    }
    LaunchedEffect(Unit) {
        listViewModel.addScanListener(readListener)
    }

    if (printConfirmed.value) {
        printConfirmed.value = false
        if (btPrinterViewModel.binder.isConnected) {
            btPrinterViewModel.printBarcode(
                count = if (printCount.value.text.isNotEmpty()) printCount.value.text.toInt() else 1,
                context = context,
                cargo = cargo.value!!,
                length = incomeCargo.value!!.lengthCargo,
                width = incomeCargo.value!!.widthCargo,
                height = incomeCargo.value!!.heightCargo,
                weight = incomeCargo.value!!.totalWeight,
                client = incomeCargo.value!!.clientDto!!.code,
                cargoType = incomeCargo.value!!.cargoTypeDto!!.name
            )
        } else {
            openSheet()
            Toast.makeText(
                context,
                "Принтер не соединен!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }



    if (incomeCargo.value == null) {
        Toast.makeText(context, "Такого груза нет в базе!", Toast.LENGTH_SHORT).show()
        onBackPressed()
    } else {
        Surface(modifier = Modifier.supportWideScreen()) {
            Scaffold(
                scaffoldState = scaffoldState,
                topBar = {
                    InsetAwareTopAppBar(
                        title = { Text(stringResource(id = R.string.income_cargo)) },
                        navigationIcon = {
                            IconButton(onClick = onBackPressed) {
                                Icon(
                                    imageVector = Icons.Filled.ArrowBack,
                                    contentDescription = stringResource(id = R.string.close)
                                )
                            }
                        },
                        actions = {
                            if (cargo.value != null && incomeCargo.value != null &&
                                cargo.value?.warehouseId == warehouseId &&
                                incomeCargo.value?.warehouseId == warehouseId &&
                                (cargo.value?.status == CargoStatus.FORMALIZED)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .wrapContentSize(Alignment.TopStart)
                                ) {
                                    IconButton(onClick = { expandDropDown.value = true }) {
                                        Icon(
                                            modifier = Modifier,
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = "more options button",
                                            tint = androidx.compose.ui.graphics.Color.White
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = expandDropDown.value,
                                        onDismissRequest = { expandDropDown.value = false },
                                    ) {
                                        DropdownMenuItem(onClick = {
                                            openPrinterDialog.value = true
                                            expandDropDown.value = false
                                        }) {
                                            Text(text = "Печать")
                                        }

                                        DropdownMenuItem(onClick = {
                                            openReturnDialog.value = true
                                            expandDropDown.value = false
                                        }) {
                                            Text(text = "Возврат")
                                        }


                                        DropdownMenuItem(onClick = {
                                            openDeleteDialog.value = true
                                            expandDropDown.value = false
                                        }) {
                                            Text(text = "Удалить")
                                        }


//                                            DropdownMenuItem(onClick = {
//                                                expandDropDown.value = false
//                                                navigateToCargo(cargo!!.barcode)
//
//                                            }) {
//                                                Text(text = "Изменить")
//                                            }
                                    }
                                }
                            }

                            if (cargo.value != null && incomeCargo.value != null &&
                                cargo.value?.warehouseId != warehouseId &&
                                incomeCargo.value?.warehouseId != warehouseId &&
                                (cargo.value?.status == CargoStatus.FORMALIZED || cargo.value?.status == CargoStatus.ONROAD)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .wrapContentSize(Alignment.TopStart)
                                ) {
                                    IconButton(onClick = { expandDropDown.value = true }) {
                                        Icon(
                                            modifier = Modifier,
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = "more options button",
                                            tint = androidx.compose.ui.graphics.Color.White
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = expandDropDown.value,
                                        onDismissRequest = { expandDropDown.value = false },
                                    ) {
                                        DropdownMenuItem(onClick = {
                                            openMovementDialog.value = true
                                            expandDropDown.value = false
                                        }) {
                                            Text(text = "Переместить")
                                        }
                                    }
                                }
                            }

                        }
                    )
                },
                content = {
                    if (openPrinterDialog.value) {
                        if (btPrinterViewModel.binder.isConnected) {
                            BarcodePrinterDialog(
                                openDialog = openPrinterDialog,
                                printConfirmed = printConfirmed,
                                printCount = printCount
                            )
                        } else {
                            openSheet()
                            Toast.makeText(
                                context,
                                "Принтер не соединен!",
                                Toast.LENGTH_SHORT
                            ).show()
                            openPrinterDialog.value = false
                        }
                    }
                    CargoReturnDialog(
                        openDialog = openReturnDialog,
                        returnConfirmed = returnConfirmed
                    )

                    CargoDeleteDialog(
                        openDialog = openDeleteDialog,
                        deleteConfirmed = deleteConfirmed
                    )

                    CargoMovementDialog(
                        openDialog = openMovementDialog,
                        movementConfirmed = movementConfirmed
                    )

                    if (returnConfirmed.value && cargo.value != null) {
                        listViewModel.returnCargo(cargo = cargo.value!!) {
                            onBackPressed()
                        }
                    }
                    if (deleteConfirmed.value && cargo.value != null) {
                        listViewModel.deleteCargo(cargo = cargo.value!!) {
                            onBackPressed()
                        }
                    }

                    if (movementConfirmed.value && cargo.value != null) {
                        listViewModel.loadCargoFromOtherWarehouse(
                            barcode = cargo.value!!.barcode,
                            warehouseId = warehouseId!!,
                            onSuccess = {
                                onBackPressed()
                                Toast.makeText(context, "Успешно!", Toast.LENGTH_SHORT).show()
                            },
                            onError = {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    LazyColumn(modifier = Modifier.fillMaxSize()) {

                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth()
                                    .clickable { },
                                elevation = 4.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    if (incomeCargo.value!!.groupCargo) {
                                        val backgroundColor = if (MaterialTheme.colors.isLight) {
                                            MaterialTheme.colors.onSurface.copy(alpha = 0.04f)
                                        } else {
                                            MaterialTheme.colors.onSurface.copy(alpha = 0.06f)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    color = backgroundColor,
                                                    shape = MaterialTheme.shapes.small
                                                ),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "Сборный груз 1/${incomeCargo.value!!.qtyInGroup}",
                                                style = MaterialTheme.typography.h6,
                                                modifier = Modifier
                                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                            )
                                        }
                                    }

                                    if (cargo.value != null) {
                                        val backgroundColor = if (MaterialTheme.colors.isLight) {
                                            MaterialTheme.colors.onSurface.copy(alpha = 0.04f)
                                        } else {
                                            MaterialTheme.colors.onSurface.copy(alpha = 0.06f)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    color = backgroundColor,
                                                    shape = MaterialTheme.shapes.small
                                                ),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "Статус: ${cargo.value!!.status.description}",
                                                style = MaterialTheme.typography.subtitle2,
                                                modifier = Modifier
                                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    color = backgroundColor,
                                                    shape = MaterialTheme.shapes.small
                                                ),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "История: ${cargo.value!!.description}",
                                                style = MaterialTheme.typography.subtitle2,
                                                modifier = Modifier
                                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Код клиента: ")
                                        Text(
                                            buildAnnotatedString {
                                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                                    append(
                                                        incomeCargo.value?.clientDto?.code ?: "code"
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Тарифный план: ")
                                        Text(
                                            buildAnnotatedString {
                                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                                    append(
                                                        incomeCargo.value?.tariffDto?.name ?: "name"
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Вид груза: ")
                                        Text(
                                            buildAnnotatedString {
                                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                                    append(
                                                        incomeCargo.value?.cargoTypeDto?.name
                                                            ?: "name"
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Д/Ш/В: ")
                                        Text(
                                            buildAnnotatedString {
                                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                                    append("${incomeCargo.value?.lengthCargo} / ${incomeCargo.value?.widthCargo} / ${incomeCargo.value?.heightCargo} м")
                                                }
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Объём: ")
                                        Text(
                                            buildAnnotatedString {
                                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                                    append(
                                                        "${
                                                            incomeCargo.value?.totalVolume!!.toBigDecimal()
                                                                .setScale(
                                                                    3,
                                                                    android.icu.math.BigDecimal.ROUND_HALF_EVEN
                                                                )
                                                        } м³"
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Вес: ")
                                        Text(
                                            buildAnnotatedString {
                                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                                    append("${incomeCargo.value?.totalWeight} кг")
                                                }
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Сумма: ")
                                        Text(
                                            buildAnnotatedString {
                                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                                    append(
                                                        "${
                                                            incomeCargo.value?.amount!!.toBigDecimal()
                                                                .setScale(
                                                                    3,
                                                                    android.icu.math.BigDecimal.ROUND_HALF_EVEN
                                                                )
                                                        } $"
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Дата и время: ")
                                        Text(
                                            buildAnnotatedString {
                                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                                    append(
                                                        cargo.value!!.createdDate
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    val bm =
                                        writer.encode(barcode, BarcodeFormat.CODE_128, 512, 128)
                                    val imageBitmap =
                                        Bitmap.createBitmap(512, 128, Bitmap.Config.ARGB_8888)

                                    for (i in 0 until 512) { //width
                                        for (j in 0 until 128) { //height
                                            imageBitmap.setPixel(
                                                i,
                                                j,
                                                if (bm[i, j]) Color.BLACK else Color.WHITE
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Image(imageBitmap.asImageBitmap(), barcode)
                                        Text(text = barcode)
                                    }
                                }

                            }
                        }
                    }
                    SnackbarHost(hostState = snackbarHostState, snackbar = {
                        Snackbar(
                            it,
                            shape = MaterialTheme.shapes.large,
                            backgroundColor = if (isSuccess.value) androidx.compose.ui.graphics.Color.Gray else androidx.compose.ui.graphics.Color.Red
                        )
                    })
                }
            )
        }
    }
}