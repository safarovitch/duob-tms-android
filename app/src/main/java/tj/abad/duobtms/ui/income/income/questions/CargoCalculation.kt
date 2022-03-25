package tj.abad.duobtms.ui.income.income.questions

import android.view.KeyCharacterMap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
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
    val warehouseId by viewModel.warehouseId.observeAsState()
    val focusMng = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isKeyBoardExist = KeyCharacterMap.deviceHasKey(BarcodeManager.KEYCODE_BARCODE)

    val cargoType =
        if (warehouseId != 0L) (result?.get(2) as Answer.CargoTypeAnswer).answer else (result?.get(3) as Answer.CargoTypeAnswer).answer
    val dimensions =
        if (warehouseId != 0L) (result?.get(6) as Answer.Dimensions).answer else (result?.get(7) as Answer.Dimensions).answer
    val tariff =
        if (warehouseId != 0L) (result?.get(3) as Answer.TariffAnswer).answer else (result?.get(4) as Answer.TariffAnswer).answer
    val manualPriceEnabled = cargoType.manualPrice

    val initCalc = getCargoCalculations(
        cargoType = cargoType,
        dimensions = dimensions,
        calcType = if (cargoType.manualPrice) "manualPrice" else if (cargoType.calculationRateWeight) "calculationRateWeight" else "negotiatedPrice",
        tariff = tariff,
        manualPrice = manualPrice?.toDouble() ?: 0.0
    )
    val (calculations, onCalculationsChanged) = remember(answer) {
        mutableStateOf(
            initCalc
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        if (manualPriceEnabled) {
            OutlinedTextField(
                value = viewModel.manualPrice.value ?: "",
                onValueChange = {
                    viewModel._manualPrice.value = when (it.toDoubleOrNull()) {
                        null -> viewModel.manualPrice.value
                        else -> it
                    }
                },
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
                            calcType = "manualPrice",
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
                        calcType = "manualPrice",
                        tariff = tariff,
                        manualPrice = if (manualPrice?.isNotEmpty() == true) manualPrice?.toDouble()
                            ?: 0.0 else 0.0
                    )
                    onCalculationsChanged(calc)
                    onAnswerSelected(calc)
                })
            )
        } else {
            onAnswerSelected(initCalc)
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