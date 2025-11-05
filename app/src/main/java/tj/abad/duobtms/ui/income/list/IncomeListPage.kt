package tj.abad.duobtms.ui.income.list

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.decode.ReadListener
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import tj.abad.duobtms.R
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.theme.primaryColor
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun IncomeListPage(
    addNewIncome: () -> Unit,
    navigateToCargo: (String) -> Unit,
    listViewModel: IncomeListViewModel,
    onBackPressed: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState()
) {
    val readListener = ReadListener { DecodeResult ->
        navigateToCargo(DecodeResult.text.dropLast(1))
    }

    val cargoListCount by listViewModel.incomeCargoListCount.observeAsState()
    val cargoListWeight by listViewModel.incomeCargoListWeight.observeAsState()
    val cargoListVolume by listViewModel.incomeCargoListVolume.observeAsState()
    val manualCargoSearchText = remember {
        mutableStateOf("")
    }
    val focusMng = LocalFocusManager.current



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
                        IconButton(onClick = onBackPressed) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                )
            },
            content = {
                Column(modifier = Modifier
                    .fillMaxSize(), horizontalAlignment = CenterHorizontally) {
                    OutlinedTextField(
                        value = manualCargoSearchText.value,
                        onValueChange = {
                            manualCargoSearchText.value = it
                        },
                        label = { Text(text = "Поиск по Штрих-коду") },
                        placeholder = { Text(text = "Введите код") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 48.dp),
                        trailingIcon = {
                            IconButton(onClick = {
                                focusMng.clearFocus()
                                navigateToCargo(manualCargoSearchText.value)
                            }) {
                                Text(text = "OK", color = primaryColor)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        keyboardActions = KeyboardActions(onAny = {
                            focusMng.clearFocus()
                            navigateToCargo(manualCargoSearchText.value)
                        })
                    )
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = stringResource(id = R.string.income_cargo),
                        tint = Blue,
                        modifier = Modifier.size(80.dp)
                    )
                    Text(text = "Сканируйте штрирх-код для",
                        color = Blue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 0.dp))
                    Text(text = "определения груза!",
                        color = Blue,
                        modifier = Modifier.padding(horizontal = 10.dp))
                    Text(text = "Количество грузов в складе: $cargoListCount",
                    modifier = Modifier.padding(top = 10.dp), fontWeight = FontWeight.Bold)
                    Text(text = "Общий объём: $cargoListVolume м³",
                    modifier = Modifier.padding(horizontal = 10.dp), fontWeight = FontWeight.Bold)
                    Text(text = "Общий вес: $cargoListWeight кг",
                    modifier = Modifier.padding(horizontal = 10.dp), fontWeight = FontWeight.Bold)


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

//@Composable
//fun IncomeCargoCard(cargo: IncomeCargo, writer: MultiFormatWriter, onClick: (String) -> Unit) {
//    Column {
//        cargo.cargoDtos.forEach { dto ->
//            Card(
//                modifier = Modifier
//                    .padding(bottom = 8.dp)
//                    .fillMaxWidth()
//                    .clickable { onClick(dto.barcode) },
//                elevation = 4.dp
//            ) {
//                Row(
//                    modifier = Modifier
//                        .padding(8.dp),
//                    horizontalArrangement = Arrangement.SpaceBetween
//                ) {
//
//                    val bm = writer.encode(dto.barcode, BarcodeFormat.CODE_128, 196, 48)
//                    val imageBitmap = Bitmap.createBitmap(196, 48, Bitmap.Config.ARGB_8888)
//
//                    for (i in 0 until 196) { //width
//                        for (j in 0 until 48) { //height
//                            imageBitmap.setPixel(i, j, if (bm[i, j]) Color.BLACK else Color.WHITE)
//                        }
//                    }
//                    val backgroundColor = if (MaterialTheme.colors.isLight) {
//                        MaterialTheme.colors.onSurface.copy(alpha = 0.04f)
//                    } else {
//                        MaterialTheme.colors.onSurface.copy(alpha = 0.06f)
//                    }
//                    Row(
//                        modifier = Modifier
//                            .fillMaxHeight()
//                            .background(
//                                color = backgroundColor,
//                                shape = MaterialTheme.shapes.small
//                            )
//                    ) {
//                        Text(
//                            text = cargo.clientDto?.code ?: "code",
//                            style = MaterialTheme.typography.h5,
//                            modifier = Modifier
//                                .padding(vertical = 4.dp, horizontal = 8.dp)
//                        )
//                    }
//                    Column(
//                        modifier = Modifier,
//                        horizontalAlignment = Alignment.CenterHorizontally
//                    ) {
//                        Image(imageBitmap.asImageBitmap(), dto.barcode)
//                        Text(text = dto.barcode, fontSize = 7.sp)
//                    }
//                }
//            }
//        }
//    }
//}