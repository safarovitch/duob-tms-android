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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.android.decode.ReadListener
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import tj.abad.duobtms.R
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.bottomsheet.BtPrinterViewModel
import tj.abad.duobtms.ui.income.list.IncomeListViewModel
import tj.abad.duobtms.utils.supportWideScreen
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun CargoPage(
    barcode: String,
    listViewModel: IncomeListViewModel,
    btPrinterViewModel: BtPrinterViewModel,
    onBackPressed: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState(),
    openSheet: () -> Unit) {
    val context = LocalContext.current
    val incomeCargo by remember {
        mutableStateOf(listViewModel.getIncomeCargoByBarcode(barcode))
    }
    val writer = MultiFormatWriter()

    if (incomeCargo == null) {
        Toast.makeText(context, "Такого груза нет в базе!", Toast.LENGTH_LONG).show()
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
                            PrintAction {
                                if (btPrinterViewModel.binder.isConnected) {
                                    btPrinterViewModel.printBarcode(context, barcode)
                                } else {
                                    openSheet()
                                    Toast.makeText(context,"Принтер не соединен!", Toast.LENGTH_SHORT).show()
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
                                                text = "Сборный груз",
                                                style = MaterialTheme.typography.h6,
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
                                                    append(incomeCargo?.cargoTypeDto?.name ?: "name")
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
                                                        LocalDateTime.now()
                                                            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    val bm = writer.encode(barcode, BarcodeFormat.CODE_128, 512, 128)
                                    val imageBitmap = Bitmap.createBitmap(512, 128, Bitmap.Config.ARGB_8888)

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
//                Column {
//                    Text(text = barcode)
//                    Spacer(modifier = Modifier.height(16.dp))
//                    Button(onClick = openSheet ) {
//                        Text(text = "openSheet")
//                    }
//                    Spacer(modifier = Modifier.height(16.dp))
//                    Button(onClick = {
//                        if (btPrinterViewModel.binder.isConnected) {
//                            btPrinterViewModel.printBarcode(context, text1.dropLast(2))
//                        } else {
//                            openSheet()
//                            Toast.makeText(context,"Принтер не соединен!", Toast.LENGTH_SHORT).show()
//                        }
//
//                    }) {
//                        Text(text = "Print")
//                    }
//
//
//                }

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
            contentDescription = stringResource(id = R.string.print_barcode)
        )
    }
}