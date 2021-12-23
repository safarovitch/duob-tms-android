package tj.abad.duobtms.ui.income.income

import android.graphics.Bitmap
import android.graphics.Color
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.bottomsheet.BarcodePrinterDialog
import tj.abad.duobtms.ui.bottomsheet.BtPrinterViewModel
import tj.abad.duobtms.ui.theme.progressIndicatorBackground
import tj.abad.duobtms.utils.supportWideScreen
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


@ExperimentalComposeUiApi
@Composable
fun SurveyQuestionsScreen(
    questions: SurveyState.Questions,
    onDonePressed: () -> Unit,
    onBackPressed: () -> Unit,
    viewModel: IncomeViewModel
) {
    val questionState = remember(questions.currentQuestionIndex) {
        questions.questionsState[questions.currentQuestionIndex]
    }
    val focusMng = LocalFocusManager.current
    val loading by viewModel.isLoading.observeAsState()
    viewModel.moveToIncomeList.observeAsState().value?.let {
        if (it) {
            viewModel._moveToIncomeList.value = false
            onBackPressed()
        }
    }

    Surface(modifier = Modifier.supportWideScreen()) {
        Scaffold(
            topBar = {
                InsetAwareTopAppBar(
                    title = { Text(stringResource(id = R.string.income_create)) },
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
            content = { innerPadding ->

                Column(modifier = Modifier.fillMaxSize()) {
                    IncomeTopAppBar(
                        questionIndex = questionState.questionIndex,
                        totalQuestionsCount = questionState.totalQuestionsCount
                    )
                    Question(
                        question = questionState.question,
                        answer = questionState.answer,
                        onAnswer = {
                            questionState.answer = it
                            questionState.enableNext = true
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(onTap = {
                                    focusMng.clearFocus()
                                })
                            }
                            .padding(innerPadding),
                    )
                }
            },
            bottomBar = {
                IncomeBottomBar(
                    questionState = questionState,
                    onPreviousPressed = { questions.currentQuestionIndex-- },
                    onNextPressed = {
                        questions.currentQuestionIndex++
                        viewModel.setResult(questions)
                    },
                    onDonePressed = onDonePressed,
                    loading = loading ?: false
                )
            }
        )
    }
}

@Composable
fun IncomeResultScreen(
    incomeViewModel: IncomeViewModel,
    btPrinterViewModel: BtPrinterViewModel,
    result: SurveyState.Result,
    onBackPressed: () -> Unit,
    openSheet: () -> Unit
) {
    val incomeCargoList by incomeViewModel.incomeCargoResult.observeAsState()
    val warehouseId by incomeViewModel.warehouseId.observeAsState()
    val context = LocalContext.current
    val printCount = remember { mutableStateOf(TextFieldValue()) }
    val printConfirmed = remember { mutableStateOf(false) }
    val openDialog = remember { mutableStateOf(false) }
    val showDialog = remember { mutableStateOf(false) }

    Surface(modifier = Modifier.supportWideScreen()) {
        Scaffold(
            topBar = {
                InsetAwareTopAppBar(
                    title = { Text(result.surveyTitle) },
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
            content = { innerPadding ->
                val modifier = Modifier.padding(innerPadding)
                IncomeResultInfo(
                    result = result,
                    modifier = modifier,
                    viewModel = hiltViewModel(),
                    list = incomeCargoList
                )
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
                        OutlinedButton(
                            onClick = onBackPressed,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(text = stringResource(id = R.string.to_main))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        if (printConfirmed.value) {
                            printConfirmed.value = false
                            if (btPrinterViewModel.binder.isConnected) {
                                incomeCargoList?.forEach { v ->
                                    v.cargoDtos.forEach {
                                        btPrinterViewModel.printBarcode(
                                            count = if (printCount.value.text.isNotEmpty()) printCount.value.text.toInt() else 1,
                                            context = context,
                                            cargo = it,
                                            length = v.lengthCargo,
                                            width = v.widthCargo,
                                            height = v.heightCargo,
                                            weight = v.weightCargo,
                                            cargoType = if (warehouseId != 0L) (result.incomeResult.result[2] as Answer.CargoTypeAnswer).answer.name else (result.incomeResult.result[3] as Answer.CargoTypeAnswer).answer.name,
                                            client = if (warehouseId != 0L) (result.incomeResult.result[0] as Answer.ClientAnswer).answer.code else (result.incomeResult.result[1] as Answer.ClientAnswer).answer.code
                                        )
                                    }
                                }

                            } else {
                                openSheet()
                                Toast.makeText(
                                    context,
                                    "Принтер не соединен!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        Button(
                            onClick = {
                                if (btPrinterViewModel.binder.isConnected)
                                    openDialog.value = true
                                else {
                                    openSheet()
                                    Toast.makeText(
                                        context,
                                        "Принтер не соединен!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(text = stringResource(id = R.string.print_barcode))
                            BarcodePrinterDialog(
                                printCount = printCount,
                                printConfirmed = printConfirmed,
                                openDialog = openDialog
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun IncomeResultInfo(
    result: SurveyState.Result,
    viewModel: IncomeViewModel,
    modifier: Modifier = Modifier,
    list: List<IncomeCargo>?
) {
    val warehouseId by viewModel.warehouseId.observeAsState()
    val calc =
        if (warehouseId != 0L) (result.incomeResult.result[7] as Answer.Calculations).answer else (result.incomeResult.result[8] as Answer.Calculations).answer
    val client by remember {
        mutableStateOf(if (warehouseId != 0L) (result.incomeResult.result[0] as Answer.ClientAnswer).answer.code else (result.incomeResult.result[1] as Answer.ClientAnswer).answer.code)
    }

    val tariff by remember {
        mutableStateOf(if (warehouseId != 0L) (result.incomeResult.result[3] as Answer.TariffAnswer).answer.name else (result.incomeResult.result[4] as Answer.TariffAnswer).answer.name)
    }
    val cargoType by remember {
        mutableStateOf(if (warehouseId != 0L) (result.incomeResult.result[2] as Answer.CargoTypeAnswer).answer.name else (result.incomeResult.result[3] as Answer.CargoTypeAnswer).answer.name)
    }
    val volume by remember {
        mutableStateOf(calc.totalVolume)
    }
    val weight by remember {
        mutableStateOf(calc.totalWeight)
    }
    val totalPrice by remember {
        mutableStateOf(calc.totalPrice)
    }
    val dimensions by remember {
        mutableStateOf(if (warehouseId != 0L) (result.incomeResult.result[6] as Answer.Dimensions).answer else (result.incomeResult.result[7] as Answer.Dimensions).answer)
    }
    val writer = MultiFormatWriter()

    LazyColumn(modifier = modifier.fillMaxSize()) {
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Код клиента: ")
                        Text(
                            buildAnnotatedString {
                                withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                    append(client)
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
                                    append(tariff)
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
                                    append(cargoType)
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
                                    append("${dimensions.cLength} / ${dimensions.cWidth} / ${dimensions.cHeight} м")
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
                                    append("$volume м³")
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
                                    append("$weight кг")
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
                                    append("$totalPrice $")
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
                    list?.forEach { v ->
                        v.cargoDtos.forEach {
                            val bm = writer.encode(it.barcode, BarcodeFormat.CODE_128, 512, 128)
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
                                Image(imageBitmap.asImageBitmap(), it.barcode)
                                Text(text = it.barcode)
                            }
                        }
                    }
                }

            }
        }
    }
}


@Composable
private fun TopAppBarTitle(
    questionIndex: Int,
    totalQuestionsCount: Int,
    modifier: Modifier = Modifier
) {
    val indexStyle = MaterialTheme.typography.caption.toSpanStyle().copy(
        fontWeight = FontWeight.Bold
    )
    val totalStyle = MaterialTheme.typography.caption.toSpanStyle()
    val text = buildAnnotatedString {
        withStyle(style = indexStyle) {
            append("${questionIndex + 1}")
        }
        withStyle(style = totalStyle) {
            append(stringResource(R.string.question_count, totalQuestionsCount))
        }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.caption,
        modifier = modifier
    )
}

@Composable
private fun IncomeTopAppBar(
    questionIndex: Int,
    totalQuestionsCount: Int,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            TopAppBarTitle(
                questionIndex = questionIndex,
                totalQuestionsCount = totalQuestionsCount,
                modifier = Modifier
                    .padding(vertical = 20.dp)
                    .align(Alignment.Center)
            )
        }
        val animatedProgress by animateFloatAsState(
            targetValue = (questionIndex + 1) / totalQuestionsCount.toFloat(),
            animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec
        )
        LinearProgressIndicator(
            progress = animatedProgress,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            backgroundColor = MaterialTheme.colors.progressIndicatorBackground
        )
    }
}

@Composable
private fun IncomeBottomBar(
    questionState: QuestionState,
    onPreviousPressed: () -> Unit,
    onNextPressed: () -> Unit,
    onDonePressed: () -> Unit,
    loading: Boolean
) {
    Surface(
        elevation = 7.dp,
        modifier = Modifier.fillMaxWidth() // .border(1.dp, MaterialTheme.colors.primary)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            if (questionState.showPrevious) {
                OutlinedButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    onClick = onPreviousPressed
                ) {
                    Text(text = stringResource(id = R.string.previous))
                }
                Spacer(modifier = Modifier.width(16.dp))
            }
            if (questionState.showDone) {
                Button(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    onClick = onDonePressed,
                    enabled = if (loading) false else questionState.enableNext
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(size = 25.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.padding(5.dp))
                    }
                    Text(text = stringResource(id = R.string.done))
                }
            } else {
                Button(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    onClick = onNextPressed,
                    enabled = questionState.enableNext
                ) {
                    Text(text = stringResource(id = R.string.next))
                }
            }
        }
    }
}
