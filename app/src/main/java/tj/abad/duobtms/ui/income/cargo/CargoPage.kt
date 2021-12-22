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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.CargoStatus
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.bottomsheet.BarcodePrinterDialog
import tj.abad.duobtms.ui.bottomsheet.BtPrinterViewModel
import tj.abad.duobtms.ui.bottomsheet.CargoDeleteDialog
import tj.abad.duobtms.ui.bottomsheet.CargoReturnDialog
import tj.abad.duobtms.ui.income.list.IncomeListViewModel
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun CargoPage(
    barcode: String,
    navigateToCargo: (String) -> Unit,
    listViewModel: IncomeListViewModel,
    btPrinterViewModel: BtPrinterViewModel,
    onBackPressed: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState(),
    openSheet: () -> Unit
) {
    val context = LocalContext.current
    val incomeCargo by remember {
        mutableStateOf(listViewModel.getIncomeCargoByBarcode(barcode))
    }
    val cargo by remember {
        mutableStateOf(listViewModel.getCargoByBarcode(barcode))
    }
    val warehouseId by listViewModel.warehouseId.observeAsState()
    val printCount = remember { mutableStateOf(TextFieldValue()) }
    val printConfirmed = remember { mutableStateOf(false) }
    val returnConfirmed = remember { mutableStateOf(false) }
    val deleteConfirmed = remember { mutableStateOf(false) }
    val writer = MultiFormatWriter()
    val expandDropDown = remember { mutableStateOf(false) }
    val openPrinterDialog = remember { mutableStateOf(false) }
    val openReturnDialog = remember { mutableStateOf(false) }
    val openDeleteDialog = remember { mutableStateOf(false) }

    if (incomeCargo == null) {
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
                            IconButton(onClick = { /* doSomething() */ }) {
                                Box {
                                    Icon(
                                        modifier = Modifier.clickable {
                                            expandDropDown.value = true
                                        },
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = "more options button",
                                        tint = androidx.compose.ui.graphics.Color.White
                                    )
                                    DropdownMenu(
                                        expanded = expandDropDown.value,
                                        onDismissRequest = { expandDropDown.value = false },
                                    ) {
                                        DropdownMenuItem(onClick = {
                                            openPrinterDialog.value = true
                                            expandDropDown.value = false
                                        }) {
                                            Text(text = "Печать")
//                                            Icon(
//                                                modifier = Modifier,
//                                                imageVector = Icons.Filled.Print,
//                                                contentDescription = stringResource(id = R.string.print_barcode),
//                                                tint = androidx.compose.ui.graphics.Color.Blue
//                                            )

                                        }

                                        if (cargo != null && incomeCargo != null && cargo!!.warehouseId == warehouseId && incomeCargo!!.warehouseId == warehouseId && cargo!!.status != CargoStatus.RETURNED) {
                                            DropdownMenuItem(onClick = {
                                                openReturnDialog.value = true
                                                expandDropDown.value = false
                                            }) {
                                                Text(text = "Возврат")
//                                                Icon(
//                                                    modifier = Modifier,
//                                                    imageVector = Icons.Filled.Refresh,
//                                                    contentDescription = stringResource(id = R.string.cargoReturn),
//                                                    tint = androidx.compose.ui.graphics.Color.Blue
//                                                )
                                            }


                                            DropdownMenuItem(onClick = {
                                                openDeleteDialog.value = true
                                                expandDropDown.value = false
                                            }) {
                                                Text(text = "Удалить")
                                                /*Icon(
                                                    modifier = Modifier,
                                                    imageVector = Icons.Filled.Delete,
                                                    contentDescription = "more options button",
                                                    tint = androidx.compose.ui.graphics.Color.Blue
                                                )*/
                                            }


                                            DropdownMenuItem(onClick = {
                                                expandDropDown.value = false
                                                navigateToCargo(cargo!!.barcode)

                                            }) {
                                                Text(text = "Изменить")
//                                            Icon(
//                                                modifier = Modifier,
//                                                imageVector = Icons.Filled.Edit,
//                                                contentDescription = "more options button",
//                                                tint = androidx.compose.ui.graphics.Color.Blue
//                                            )
                                            }
                                        }
                                    }
                                }
                                BarcodePrinterDialog(
                                    openDialog = openPrinterDialog,
                                    printConfirmed = printConfirmed,
                                    printCount = printCount
                                )

                                CargoReturnDialog(
                                    openDialog = openReturnDialog,
                                    returnConfirmed = returnConfirmed
                                ) {
                                    onBackPressed()
                                }

                                CargoDeleteDialog(
                                    openDialog = openDeleteDialog,
                                    deleteConfirmed = deleteConfirmed
                                ) {
                                    onBackPressed()
                                }

                                if (printConfirmed.value) {
                                    printConfirmed.value = false
                                    if (btPrinterViewModel.binder.isConnected) {
                                        btPrinterViewModel.printBarcode(
                                            count = if (printCount.value.text.isNotEmpty()) printCount.value.text.toInt() else 2,
                                            context = context,
                                            cargo = cargo!!,
                                            length = incomeCargo!!.lengthCargo,
                                            width = incomeCargo!!.widthCargo,
                                            height = incomeCargo!!.heightCargo,
                                            weight = incomeCargo!!.totalWeight,
                                            client = incomeCargo!!.clientDto!!.code,
                                            cargoType = incomeCargo!!.cargoTypeDto!!.name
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
                                if (returnConfirmed.value && cargo != null) {
                                    listViewModel.returnCargo(cargo = cargo!!)
                                }
                                if (deleteConfirmed.value && cargo != null) {
                                    listViewModel.deleteCargo(cargo = cargo!!)
                                }
                            }
                        }
                    )
                },
                content = {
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
                                    if (incomeCargo!!.groupCargo) {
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
                                                text = "Сборный груз 1/${incomeCargo!!.qtyInGroup}",
                                                style = MaterialTheme.typography.h6,
                                                modifier = Modifier
                                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                            )
                                        }
                                    }

                                    if (cargo != null) {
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
                                                text = "Статус: ${cargo!!.status.description}",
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
                                                    append(incomeCargo?.clientDto?.code ?: "code")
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
                                                    append(incomeCargo?.tariffDto?.name ?: "name")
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
                                                        incomeCargo?.cargoTypeDto?.name ?: "name"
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
                                                    append("${incomeCargo?.lengthCargo} / ${incomeCargo?.widthCargo} / ${incomeCargo?.heightCargo} м")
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
                                                    append("${incomeCargo?.totalVolume} м³")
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
                                                    append("${incomeCargo?.totalWeight} кг")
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
                                                    append("${incomeCargo?.amount} $")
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
                                                        cargo!!.createdDate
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
                }
            )
        }
    }
}

@Composable
fun PrintAction(print: () -> Unit) {
    IconButton(onClick = print) {
        Icon(
            modifier = Modifier,
            imageVector = Icons.Filled.Print,
            contentDescription = stringResource(id = R.string.print_barcode),
            tint = androidx.compose.ui.graphics.Color.White
        )
    }
}