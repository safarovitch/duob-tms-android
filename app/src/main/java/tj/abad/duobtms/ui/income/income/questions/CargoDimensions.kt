package tj.abad.duobtms.ui.income.income.questions

import android.view.KeyCharacterMap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.android.decode.BarcodeManager
import tj.abad.duobtms.data.remote.model.CargoDimensionsModel
import tj.abad.duobtms.ui.income.income.Answer

@ExperimentalComposeUiApi
@Composable
fun CargoDimensions(
    answer: Answer.Dimensions,
    onAnswerSelected: (CargoDimensionsModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val openGroupCargoDialog = remember { mutableStateOf(false) }
    val selected = answer.answer
    val focusMng = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isKeyBoardExist = KeyCharacterMap.deviceHasKey(BarcodeManager.KEYCODE_BARCODE)

    val cWeight = remember { mutableStateOf(selected.cWeight) }
    val cLength = remember { mutableStateOf(selected.cLength) }
    val cWidth = remember { mutableStateOf(selected.cWidth) }
    val cHeight = remember { mutableStateOf(selected.cHeight) }
    val quantity = remember { mutableStateOf(selected.quantity) }
    val groupCargo = remember { mutableStateOf(selected.groupCargo) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .clickable {
                    openGroupCargoDialog.value = true

                }
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Сборный груз")
            Checkbox(
                colors = CheckboxDefaults.colors(MaterialTheme.colors.primary),
                checked = groupCargo.value,
                onCheckedChange = {
                    openGroupCargoDialog.value = true
                })

            GroupCargoDialog(openDialog = openGroupCargoDialog, currentValue = groupCargo) {
                val dimensions = CargoDimensionsModel(
                    cWeight = cWeight.value,
                    cLength = cLength.value,
                    cWidth = cWidth.value,
                    cHeight = cHeight.value,
                    quantity = quantity.value,
                    groupCargo = groupCargo.value
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            }
        }
        OutlinedTextField(
            value = cWeight.value,
            onValueChange = {
                cWeight.value = it
                val dimensions = CargoDimensionsModel(
                    cWeight = it,
                    cLength = cLength.value,
                    cWidth = cWidth.value,
                    cHeight = cHeight.value,
                    quantity = quantity.value,
                    groupCargo = groupCargo.value
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Вес") },
            placeholder = { Text(text = "Введите вес груза") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged {
                    if (it.isFocused && isKeyBoardExist) {
                        keyboardController?.hide()
                    }
                }
                .onPreviewKeyEvent {
                    if (isKeyBoardExist) onPreviewKeyEventResponse(it, focusMng) else false
                },
            trailingIcon = {
                Text(text = "кг")
            },
            isError = if (cWeight.value.isNotEmpty()) cWeight.value.toDoubleOrNull() == null else false,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            keyboardActions = KeyboardActions(onAny = { focusMng.moveFocus(FocusDirection.Down) })
        )
        OutlinedTextField(
            value = cLength.value,
            onValueChange = {
                cLength.value = it
                val dimensions = CargoDimensionsModel(
                    cWeight = cWeight.value,
                    cLength = it,
                    cWidth = cWidth.value,
                    cHeight = cHeight.value,
                    quantity = quantity.value,
                    groupCargo = groupCargo.value
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Длина") },
            placeholder = { Text(text = "Введите длину груза") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged {
                    if (it.isFocused && isKeyBoardExist) {
                        keyboardController?.hide()
                    }
                }
                .onPreviewKeyEvent {
                    if (isKeyBoardExist) onPreviewKeyEventResponse(it, focusMng) else false
                },
            trailingIcon = {
                Text(text = "м")
            },
            isError = if (cLength.value.isNotEmpty()) cLength.value.toDoubleOrNull() == null else false,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            keyboardActions = KeyboardActions(onAny = { focusMng.moveFocus(FocusDirection.Down) })
        )
        OutlinedTextField(
            value = cWidth.value,
            onValueChange = {
                cWidth.value = it
                val dimensions = CargoDimensionsModel(
                    cWeight = cWeight.value,
                    cLength = cLength.value,
                    cWidth = it,
                    cHeight = cHeight.value,
                    quantity = quantity.value,
                    groupCargo = groupCargo.value
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Ширина") },
            placeholder = { Text(text = "Введите ширину груза") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged {
                    if (it.isFocused && isKeyBoardExist) {
                        keyboardController?.hide()
                    }
                }
                .onPreviewKeyEvent {
                    if (isKeyBoardExist) onPreviewKeyEventResponse(it, focusMng) else false
                },
            trailingIcon = {
                Text(text = "м")
            },
            isError = if (cWidth.value.isNotEmpty()) cWidth.value.toDoubleOrNull() == null else false,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            keyboardActions = KeyboardActions(onAny = { focusMng.moveFocus(FocusDirection.Down) })
        )
        OutlinedTextField(
            value = cHeight.value,
            onValueChange = {
                cHeight.value = it
                val dimensions = CargoDimensionsModel(
                    cWeight = cWeight.value,
                    cLength = cLength.value,
                    cWidth = cWidth.value,
                    cHeight = it,
                    quantity = quantity.value,
                    groupCargo = groupCargo.value
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Высота") },
            placeholder = { Text(text = "Введите высоту груза") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged {
                    if (it.isFocused && isKeyBoardExist) {
                        keyboardController?.hide()
                    }
                }
                .onPreviewKeyEvent {
                    if (isKeyBoardExist) onPreviewKeyEventResponse(it, focusMng) else false
                },
            trailingIcon = {
                Text(text = "м")
            },
            isError = if (cHeight.value.isNotEmpty()) cHeight.value.toDoubleOrNull() == null else false,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            keyboardActions = KeyboardActions(onAny = { focusMng.moveFocus(FocusDirection.Down) })
        )
        OutlinedTextField(
            value = quantity.value,
            onValueChange = {
                quantity.value = it
                val dimensions = CargoDimensionsModel(
                    cWeight = cWeight.value,
                    cLength = cLength.value,
                    cWidth = cWidth.value,
                    cHeight = cHeight.value,
                    quantity = it,
                    groupCargo = groupCargo.value
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Количество мест") },
            placeholder = { Text(text = "Введите количество груза") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged {
                    if (it.isFocused && isKeyBoardExist) {
                        keyboardController?.hide()
                    }
                }
                .onPreviewKeyEvent {
                    if (isKeyBoardExist) onPreviewKeyEventResponse(it, focusMng) else false
                },
            trailingIcon = {
                Text(text = "шт")
            },
            isError = if (quantity.value.isNotEmpty()) quantity.value.toIntOrNull() == null else false,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            keyboardActions = KeyboardActions(onAny = { focusMng.clearFocus() })
        )


    }
}

fun isFormValid(dimensionsModel: CargoDimensionsModel): Boolean =
    dimensionsModel.cWeight.toDoubleOrNull() != null
            && dimensionsModel.cLength.toDoubleOrNull() != null
            && dimensionsModel.cWidth.toDoubleOrNull() != null
            && dimensionsModel.cHeight.toDoubleOrNull() != null
            && dimensionsModel.quantity.toIntOrNull() != null

fun onPreviewKeyEventResponse(event: KeyEvent, focusMng: FocusManager): Boolean =
    when (event.nativeKeyEvent.keyCode) {
        20, 66, 61 -> {
            if (event.nativeKeyEvent.downTime == event.nativeKeyEvent.eventTime) {
                focusMng.moveFocus(FocusDirection.Down)
            }
            true
        }
        19 -> {
            if (event.nativeKeyEvent.downTime == event.nativeKeyEvent.eventTime) {
                focusMng.moveFocus(FocusDirection.Up)
            }
            true
        }
        55 -> true
        else -> false
    }

@Composable
fun GroupCargoDialog(
    openDialog: MutableState<Boolean>,
    currentValue: MutableState<Boolean>,
    onClick: () -> Unit
) {
    MaterialTheme {
        Column {
            if (openDialog.value) {

                AlertDialog(
                    onDismissRequest = {
                        openDialog.value = false
                    },
                    title = {
                        if (currentValue.value)
                            Text(text = "Вы уверены что это НЕ сборный груз?")
                        else
                            Text(text = "Вы уверены что это сборный груз?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                currentValue.value = !currentValue.value
                                onClick()
                            }) {
                            Text("Да")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                openDialog.value = false
                            }) {
                            Text("Отмена")
                        }
                    }
                )
            }
        }

    }
}