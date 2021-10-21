package tj.abad.duobtms.ui.outcome.application

import android.widget.Toast
import androidx.compose.foundation.layout.*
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
fun ApplicationCargosPage(
    clientId: Long,
    applicationCargoViewModel: ApplicationCargoViewModel,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val applicationCargos = remember {
        mutableStateListOf<IncomeCargo>()
    }
    val scaffoldState = rememberScaffoldState()
    val writer = MultiFormatWriter()

    // adding barcode scanner listener
    val barcodeReadListener = ReadListener { DecodeResult ->
        val d = applicationCargoViewModel.getIncomeCargoByBarcode(DecodeResult.text.dropLast(1))
        if (d == null) {
            Toast.makeText(context, "Такого груза нет в базе!", Toast.LENGTH_LONG).show()
        } else {
            if (d.clientId != clientId){
                Toast.makeText(context, "Это груз другого клиента!", Toast.LENGTH_LONG).show()
                return@ReadListener
            }
            if (applicationCargos.find { v -> v.id == d.id } == null) {
                applicationCargos.add(d)
                Toast.makeText(context, "Успешно загружено!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Груз уже в заявке!", Toast.LENGTH_LONG).show()
            }
        }

    }

    DisposableEffect(Unit) {
        onDispose {
            applicationCargoViewModel.removeScanListener(barcodeReadListener)
        }
    }

    LaunchedEffect(Unit) {
        applicationCargoViewModel.addScanListener(barcodeReadListener)

    }
    Surface(modifier = Modifier.supportWideScreen()) {
        Scaffold(
            scaffoldState = scaffoldState,
            topBar = {
                InsetAwareTopAppBar(
                    title = { Text("Заявка на выдачу") },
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
                    itemsIndexed(applicationCargos) { index, cargo ->
                        LoadCargoCard(cargo = cargo, index = index, writer = writer, hasDelete = true) {
                            applicationCargos.remove(it)
                            Toast.makeText(context, "Успешно удалено!", Toast.LENGTH_LONG).show()
                        }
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
//                        OutlinedButton(
//                            onClick = onBackPressed,
//                            modifier = Modifier
//                                .weight(1f)
//                                .height(48.dp)
//                        ) {
//                            Text(text = stringResource(id = R.string.to_main))
//                        }
//                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                            onClick = {

                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(text = stringResource(id = R.string.done))
                        }
                    }
                }
            }
        )
    }
}