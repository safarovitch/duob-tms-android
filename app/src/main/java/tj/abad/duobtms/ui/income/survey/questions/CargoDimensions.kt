package tj.abad.duobtms.ui.income.survey.questions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import tj.abad.duobtms.data.remote.model.CargoDimensionsModel
import tj.abad.duobtms.ui.income.survey.Answer

@Composable
fun CargoDimensions(
    answer: Answer.Dimensions,
    onAnswerSelected: (CargoDimensionsModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = answer.answer
    val focusRequester = remember { FocusRequester() }
    val focusMng = LocalFocusManager.current

    val (dimensions, onDimensionsChanged) = remember(answer) { mutableStateOf(selected) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = dimensions.cWeight,
            onValueChange = {
                onDimensionsChanged(
                    getDimensionsOnChange(
                        dimensionsModel = dimensions,
                        cWeight = it
                    )
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Вес") },
            placeholder = { Text(text = "Введите вес груза") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Text(text = "кг")
            },
            isError = if (dimensions.cWeight.isNotEmpty()) dimensions.cWeight.toDoubleOrNull() == null else false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusMng.moveFocus(FocusDirection.Down) })
        )
        OutlinedTextField(
            value = dimensions.cLength,
            onValueChange = {
                onDimensionsChanged(
                    getDimensionsOnChange(
                        dimensionsModel = dimensions,
                        cLength = it
                    )
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Длина") },
            placeholder = { Text(text = "Введите длину груза") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Text(text = "м")
            },
            isError = if (dimensions.cLength.isNotEmpty()) dimensions.cLength.toDoubleOrNull() == null else false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusMng.moveFocus(FocusDirection.Down) })
        )
        OutlinedTextField(
            value = dimensions.cWidth,
            onValueChange = {
                onDimensionsChanged(
                    getDimensionsOnChange(
                        dimensionsModel = dimensions,
                        cWidth = it
                    )
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Ширина") },
            placeholder = { Text(text = "Введите ширину груза") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Text(text = "м")
            },
            isError = if (dimensions.cWidth.isNotEmpty()) dimensions.cWidth.toDoubleOrNull() == null else false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusMng.moveFocus(FocusDirection.Down) })
        )
        OutlinedTextField(
            value = dimensions.cHeight,
            onValueChange = { v ->
                onDimensionsChanged(
                    getDimensionsOnChange(
                        dimensionsModel = dimensions,
                        cHeight = v
                    )
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Высота") },
            placeholder = { Text(text = "Введите высоту груза") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Text(text = "м")
            },
            isError = if (dimensions.cHeight.isNotEmpty()) dimensions.cHeight.toDoubleOrNull() == null else false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusMng.moveFocus(FocusDirection.Down) })
        )
        OutlinedTextField(
            value = dimensions.amount,
            onValueChange = {
                onDimensionsChanged(
                    getDimensionsOnChange(
                        dimensionsModel = dimensions,
                        amount = it
                    )
                )
                if (isFormValid(dimensions)) {
                    onAnswerSelected(dimensions)
                }
            },
            label = { Text(text = "Количество мест") },
            placeholder = { Text(text = "Введите количество груза") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                Text(text = "шт")
            },
            isError = if (dimensions.amount.isNotEmpty()) dimensions.amount.toIntOrNull() == null else false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
            keyboardActions = KeyboardActions(onAny = { focusMng.clearFocus() })
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onDimensionsChanged(
                        getDimensionsOnChange(
                            dimensionsModel = dimensions,
                            groupCargo = !dimensions.groupCargo
                        )
                    )
                    if (isFormValid(dimensions)) {
                        onAnswerSelected(dimensions)
                    }
                }
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Сборный груз")
            Checkbox(
                colors = CheckboxDefaults.colors(MaterialTheme.colors.primary),
                checked = dimensions.groupCargo,
                onCheckedChange = {
                    onDimensionsChanged(
                        getDimensionsOnChange(
                            dimensionsModel = dimensions,
                            groupCargo = it
                        )
                    )
                    if (isFormValid(
                            getDimensionsOnChange(
                                dimensionsModel = dimensions,
                                groupCargo = it
                            )
                        )
                    ) {
                        onAnswerSelected(dimensions)
                    }
                })
        }
    }
}

fun isFormValid(dimensionsModel: CargoDimensionsModel): Boolean = dimensionsModel.cWeight.toDoubleOrNull() != null
            && dimensionsModel.cLength.toDoubleOrNull() != null
            && dimensionsModel.cWidth.toDoubleOrNull() != null
            && dimensionsModel.cHeight.toDoubleOrNull() != null
            && dimensionsModel.amount.toIntOrNull() != null

fun getDimensionsOnChange(
    dimensionsModel: CargoDimensionsModel,
    cWeight: String? = null,
    cLength: String? = null,
    cWidth: String? = null,
    cHeight: String? = null,
    amount: String? = null,
    groupCargo: Boolean? = null
): CargoDimensionsModel {
    return CargoDimensionsModel(
        cWeight = cWeight ?: dimensionsModel.cWeight,
        cWidth = cWidth ?: dimensionsModel.cWidth,
        cLength = cLength ?: dimensionsModel.cLength,
        cHeight = cHeight ?: dimensionsModel.cHeight,
        amount = amount ?: dimensionsModel.amount,
        groupCargo = groupCargo ?: dimensionsModel.groupCargo
    )
}