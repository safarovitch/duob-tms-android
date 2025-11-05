package tj.abad.duobtms.ui.outcome.application

import android.icu.math.BigDecimal
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.decode.ReadListener
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.launch
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.CargoStatus
import tj.abad.duobtms.data.remote.model.CargoStorage
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.components.ShimmerCargoCard
import tj.abad.duobtms.ui.road.loading.LoadCargoCard
import tj.abad.duobtms.utils.clearFocusOnKeyboardDismiss
import tj.abad.duobtms.utils.supportWideScreen
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit


@Composable
fun ApplicationCargosPage(
    clientId: Long,
    applicationId: String?,
    applicationCargoViewModel: ApplicationCargoViewModel,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val focusMng = LocalFocusManager.current
    val warehouseId by applicationCargoViewModel.warehouseId.observeAsState()
    val client by applicationCargoViewModel.client.observeAsState()
    val cargoStorages by applicationCargoViewModel.cargoStorages.observeAsState(listOf())
    val isLoading by applicationCargoViewModel.isLoading.observeAsState(false)
    var application by remember { mutableStateOf<Application?>(null) }
    val applicationCargos = remember { mutableStateListOf<IncomeCargo>() }
    
    LaunchedEffect(applicationId, client) {
        application = when {
            applicationId != null -> {
                applicationCargoViewModel.getApplicationById(applicationId)
            }
            client != null -> {
                applicationCargoViewModel.getApplicationByClientId(client!!.id!!)
            }
            else -> null
        }
    }
    
    LaunchedEffect(application) {
        if (application != null) {
            val cargos = applicationCargoViewModel.getAllApplicationCargos(application!!.id)
            applicationCargos.clear()
            applicationCargos.addAll(cargos)
        }
    }
    var sum by remember {
        mutableStateOf(0.0)
    }
    val truckNumber = remember { mutableStateOf(application?.numberVehicle) }
    val scaffoldState = rememberScaffoldState()
    val isSuccess = remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val writer = MultiFormatWriter()

    // adding barcode scanner listener
    val barcodeReadListener = ReadListener { DecodeResult ->
        focusMng.clearFocus()
        val barcode = DecodeResult.text.dropLast(1)
        scope.launch {
            val cargo = applicationCargoViewModel.getIncomeCargoByBarcode(barcode)
            if (cargo == null) {
                isSuccess.value = false
                snackbarHostState.showSnackbar("Такого груза нет в базе!")
                return@launch
            }
            if (cargo.clientId != clientId) {
                isSuccess.value = false
                snackbarHostState.showSnackbar("Это груз другого клиента!")
                return@launch
            }
            if (cargo.cargoDtos[0].warehouseId != warehouseId) {
                isSuccess.value = false
                snackbarHostState.showSnackbar("Этот груз не в складе!")
                return@launch
            }
            if (applicationCargos.find { v -> v.cargoDtos[0].barcode == barcode } == null) {
                applicationCargos.add(cargo)
                sum = getAmountOfChosenCargos(applicationCargos, cargoStorages)
                isSuccess.value = true
                snackbarHostState.showSnackbar("Успешно загружено!")
            } else {
                isSuccess.value = false
                snackbarHostState.showSnackbar("Груз уже в заявке!")
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            applicationCargoViewModel.removeScanListener(barcodeReadListener)
        }
    }

    LaunchedEffect(Unit) {
        val currentApplication = application
        if (currentApplication == null || currentApplication.status == CargoStatus.DRAFT) {
            applicationCargoViewModel.addScanListener(barcodeReadListener)
        }
        applicationCargoViewModel.getClientById(clientId)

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
                    if (application != null) {
                        sum = getAmountOfChosenCargos(applicationCargos, cargoStorages)
                    }
                    if (isLoading) {
                        items(5) { // Show 5 shimmer cards while loading
                            ShimmerCargoCard()
                        }
                    } else {
                        items(applicationCargos) { cargo ->
                            val currentApplication = application
                            LoadCargoCard(
                                cargo = cargo,
                                index = applicationCargos.indexOf(cargo),
                                writer = writer,
                                hasDelete = currentApplication == null || (currentApplication.status == CargoStatus.DRAFT)
                            ) {
                                applicationCargos.remove(it)
                                sum = getAmountOfChosenCargos(applicationCargos, cargoStorages)
                                Toast.makeText(context, "Успешно удалено!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                SnackbarHost(hostState = snackbarHostState, snackbar = {
                    Snackbar(
                        it,
                        shape = MaterialTheme.shapes.large,
                        backgroundColor = if (isSuccess.value) Color.Gray else Color.Red
                    )
                })
            },
            bottomBar = {
                Surface(
                    elevation = 7.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    ) {
                        val currentApplication = application
                        if (currentApplication == null || currentApplication.status == CargoStatus.DRAFT) {
                            OutlinedTextField(
                                value = truckNumber.value ?: "",
                                onValueChange = {
                                    truckNumber.value = it
                                },
                                label = { Text(text = "Номер машины") },
                                placeholder = { Text(text = "Введите номер машины") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(85.dp)
                                    .padding(10.dp)
                                    .clearFocusOnKeyboardDismiss()
                            )
                        } else {
                            Row {
                                Text(
                                    text = "Номер машины: ",
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .weight(1f)
                                )
                                Text(
                                    text = currentApplication.numberVehicle!!,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Summarize,
                                    contentDescription = "Сумма"
                                )
                                Text(
                                    text = " ${
                                        sum.toBigDecimal().setScale(2, BigDecimal.ROUND_HALF_EVEN)
                                    }$", style = MaterialTheme.typography.h6
                                )

                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = "Баланс"
                                )
                                Text(
                                    text = " ${client?.balance}$",
                                    style = MaterialTheme.typography.h6
                                )

                            }
                        }

                        Row {
                            val currentApplication = application
                            if (currentApplication != null) {
                                when (currentApplication.status) {
                                    CargoStatus.ISSUED -> Text(text = "Грузы выданы!")
                                    CargoStatus.WAITING -> Text(text = "В ожидании оплаты!")
                                    CargoStatus.DRAFT -> {
                                        OutlinedButton(
                                            onClick = {
                                                applicationCargoViewModel.changeDraftApplication(
                                                    currentApplication.id,
                                                    getCargosIds(applicationCargos),
                                                    sum,
                                                    truckNumber.value
                                                ) {
                                                onBackPressed()
                                                }

                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text(text = stringResource(id = R.string.save))
                                        }
                                        Button(
                                            onClick = {
                                                if (truckNumber.value != null) {
                                                    applicationCargoViewModel.sendDraftApplication(
                                                        currentApplication.id,
                                                        getCargosIds(applicationCargos),
                                                        sum, truckNumber.value!!
                                                    ) {
                                                        onBackPressed()
                                                    }
                                                } else {
                                                    Toast.makeText(
                                                        context,
                                                        "Введите номер машины",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .padding(start = 5.dp)
                                        ) {
                                            Text(text = "Отправить")
                                        }
                                    }
                                    CargoStatus.PAID -> {
                                        Button(
                                            onClick = {
                                                applicationCargoViewModel.changeApplicationStatus(
                                                    currentApplication.id
                                                ) {
                                                    onBackPressed()
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text(text = "Подтвердить выдачу")
                                        }
                                    }
                                    else -> Button(
                                        onClick = {
                                            if (truckNumber.value != null) {
                                                applicationCargoViewModel.loadCargosIntoApplication(
                                                    getCargosIds(applicationCargos),
                                                    clientId,
                                                    sum,
                                                    truckNumber.value!!
                                                )
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "Введите номер машины",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text(text = stringResource(id = R.string.done))
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        applicationCargoViewModel.createDraftApplicationWithCargos(
                                            getCargosIds(applicationCargos),
                                            clientId,
                                            sum,
                                            truckNumber.value
                                        )
                                        onBackPressed()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(text = stringResource(id = R.string.save))
                                }
                                Button(
                                    onClick = {
                                        if (truckNumber.value != null) {
                                            applicationCargoViewModel.loadCargosIntoApplication(
                                                getCargosIds(applicationCargos),
                                                clientId,
                                                sum,
                                                truckNumber.value!!
                                            )
                                            onBackPressed()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Введите номер машины",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .padding(start = 5.dp)
                                ) {
                                    Text(text = stringResource(id = R.string.done))
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

fun getAmountOfChosenCargos(icList: List<IncomeCargo>, cargoStorages: List<CargoStorage>): Double {
    if (icList.isEmpty()) return 0.0
    
    // Create a map for faster cargo storage lookups
    val cargoStorageMap = cargoStorages.associateBy { it.id }
    val processedIds = mutableSetOf<String>()
    
    return icList.sumOf { ic ->
        val icId = ic.id!!
        if (processedIds.contains(icId)) return@sumOf 0.0
        processedIds.add(icId)
        
        var sum = 0.0
        
        // Add base amount if not paid
        if (ic.cargoDtos[0].status != CargoStatus.PAID) {
            sum += ic.amount
        }
        
        // Add storage costs
        val cargoStorage = cargoStorageMap[ic.cargoDtos[0].cargoStorageId]
        if (cargoStorage != null) {
            val hours = getHoursAfterExpiringFreeDays(ic.cargoDtos[0], cargoStorage.freeTime)
            sum += hours * cargoStorage.price / 24 * ic.totalVolume / ic.qtyInGroup
        }
        
        sum
    }
}

fun getCargosIds(icList: List<IncomeCargo>): List<String> {
    return icList.flatMap { ic -> ic.cargoDtos.map { c -> c.id } }
}

fun getHoursAfterExpiringFreeDays(cargo: Cargo, freeTime: Int): Long {
    val arrivalDate = LocalDateTime.parse(cargo.arrivalDate)
    val expiredDate: LocalDateTime? = arrivalDate.plusDays(freeTime.toLong())
    val now: LocalDateTime = LocalDateTime.now()
    if (expiredDate!!.toInstant(ZoneOffset.of(Clock.systemUTC().zone.id))
            .toEpochMilli() < now.toInstant(ZoneOffset.of(Clock.systemUTC().zone.id))
            .toEpochMilli()
    ) {
        val time: Long = now.toInstant(ZoneOffset.of(Clock.systemUTC().zone.id))
            .toEpochMilli() - expiredDate.toInstant(
            ZoneOffset.of(
                Clock.systemUTC().zone.id
            )
        ).toEpochMilli()
        return TimeUnit.HOURS.convert(time, TimeUnit.MILLISECONDS)
    }
    return 0L
}
