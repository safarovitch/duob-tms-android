package tj.abad.duobtms.ui.income.income.questions

import android.view.KeyCharacterMap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.android.decode.BarcodeManager
import tj.abad.duobtms.data.remote.model.CargoCalculationModel
import tj.abad.duobtms.ui.income.income.Answer
import tj.abad.duobtms.ui.income.income.IncomeViewModel
import tj.abad.duobtms.ui.theme.primaryColor
import tj.abad.duobtms.utils.getCargoCalculations

@ExperimentalComposeUiApi
@Composable
fun CargoCalculation(
    answer: Answer.Calculations?,
    onAnswerSelected: (CargoCalculationModel) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IncomeViewModel
) {
    val result by viewModel.result.observeAsState()
    val manualPrice by viewModel.manualPrice.observeAsState()
    val manualPriceEnabled by viewModel.manualPriceEnabled.observeAsState()
    val warehouseId by viewModel.warehouseId.observeAsState()
    val selected = answer?.answer
    val focusRequester = remember { FocusRequester() }
    val focusMng = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isKeyBoardExist = KeyCharacterMap.deviceHasKey(BarcodeManager.KEYCODE_BARCODE)

    val cargoType = if(warehouseId != 0L) (result?.get(2) as Answer.CargoTypeAnswer).answer else (result?.get(3) as Answer.CargoTypeAnswer).answer
    val dimensions = if(warehouseId != 0L) (result?.get(6) as Answer.Dimensions).answer else (result?.get(7) as Answer.Dimensions).answer
    val tariff = if(warehouseId != 0L) (result?.get(3) as Answer.TariffAnswer).answer else (result?.get(4) as Answer.TariffAnswer).answer

    var expanded by remember { mutableStateOf(false) }
    val suggestions = mapOf(
        "calculationRateWeight" to "Расчет по норме и весу",
        "manualPrice" to "Ручная цена",
        "negotiatedPrice" to "Договорная цена"
    )
        .toList().filter { v ->
            when (v.first) {
                "calculationRateWeight" -> cargoType.calculationRateWeight
                "manualPrice" -> cargoType.manualPrice
                "negotiatedPrice" -> cargoType.negotiatedPrice
                else -> false
            }
        }
    var selectedText by remember {
        mutableStateOf(
            if (manualPriceEnabled != true) suggestions[0] else suggestions.filter { v -> v.first == "manualPrice" }[0]
        )
    }

    var textFieldSize by remember { mutableStateOf(Size.Zero) }

    val icon = if (expanded)
        Icons.Filled.ArrowDropUp
    else
        Icons.Filled.ArrowDropDown

    val initCalc = getCargoCalculations(
        cargoType = cargoType,
        dimensions = dimensions,
        calcType = selectedText.first,
        tariff = tariff,
        manualPrice = manualPrice?.toDouble() ?: 0.0
    )

    if (selected == null) {
        onAnswerSelected(initCalc)
    }
    val (calculations, onCalculationsChanged) = remember(answer) {
        mutableStateOf(
            selected ?: initCalc
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Column {
            OutlinedTextField(
                value = selectedText.second,
                onValueChange = { },
                label = { Text(text = "Тип расчета") },
                placeholder = { Text(text = "Выберите тип расчета") },
                singleLine = true,
                readOnly = true,
                modifier = Modifier
                    .onFocusChanged { if (it.isFocused) expanded = !expanded }
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onGloballyPositioned { textFieldSize = it.size.toSize() },
                trailingIcon = {
                    IconButton(onClick = { focusRequester.requestFocus() }) {
                        Icon(icon, contentDescription = "")
                    }
                }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                    focusMng.clearFocus()
                },
                modifier = Modifier
                    .width(with(LocalDensity.current) { textFieldSize.width.toDp() })
            ) {
                suggestions.toList().forEachIndexed { index, label ->
                    DropdownMenuItem(onClick = {
                        selectedText = label
                        viewModel._manualPriceEnabled.value = selectedText.first == "manualPrice"
                        expanded = !expanded
                        focusMng.clearFocus()
                        val calc = getCargoCalculations(
                            cargoType = cargoType,
                            dimensions = dimensions,
                            calcType = label.first,
                            tariff = tariff,
                            manualPrice = manualPrice?.toDouble() ?: 0.0
                        )
                        onCalculationsChanged(calc)
                        onAnswerSelected(calc)
                    }) {
                        Text(text = label.second)
                    }
                    if (index != suggestions.toList().lastIndex) Divider()
                }
            }
        }

        if (manualPriceEnabled == true) {
            OutlinedTextField(
                value = viewModel.manualPrice.value ?: "",
                onValueChange = { viewModel._manualPrice.value = it },
                label = { Text(text = "Цена за 1 кг ($)") },
                placeholder = { Text(text = "Выберите цену за 1 кг") },
                singleLine = true,
                isError = if (manualPrice?.isNotEmpty() == true) manualPrice?.toDoubleOrNull() == null else false,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged {
                        if (it.isFocused && isKeyBoardExist) {
                            keyboardController?.hide()
                        }
                    }
                    .onPreviewKeyEvent {
                        if (isKeyBoardExist) {
                            when (it.nativeKeyEvent.keyCode) {
                                20, 66, 61, 19, 55 -> true
                                else -> false
                            }
                        } else false
                    },
                trailingIcon = {
                    IconButton(onClick = {
                        focusMng.clearFocus()
                        val calc = getCargoCalculations(
                            cargoType = cargoType,
                            dimensions = dimensions,
                            calcType = selectedText.first,
                            tariff = tariff,
                            manualPrice = if (manualPrice?.isNotEmpty() == true) manualPrice?.toDouble()
                                ?: 0.0 else 0.0
                        )
                        onCalculationsChanged(calc)
                        onAnswerSelected(calc)
                    }) {
                        Text(text = "OK", color = primaryColor)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                keyboardActions = KeyboardActions(onAny = {
                    focusMng.clearFocus()
                    val calc = getCargoCalculations(
                        cargoType = cargoType,
                        dimensions = dimensions,
                        calcType = selectedText.first,
                        tariff = tariff,
                        manualPrice = if (manualPrice?.isNotEmpty() == true) manualPrice?.toDouble()
                            ?: 0.0 else 0.0
                    )
                    onCalculationsChanged(calc)
                    onAnswerSelected(calc)
                })
            )
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clickable { },
            elevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(32.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Цена за 1 кг: ")
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                append(calculations.priceOne.toString() + " $")
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Цена за 1 куб: ")
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                append(calculations.priceOneVolume.toString() + " $")
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Общий вес: ")
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                append(calculations.totalWeight.toString() + " кг")
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Общий объём: ")
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.W900)) {
                                append(calculations.totalVolume.toString() + " м³")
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
                                append(calculations.totalPrice.toString() + " $")
                            }
                        }
                    )
                }

            }
        }
    }
}