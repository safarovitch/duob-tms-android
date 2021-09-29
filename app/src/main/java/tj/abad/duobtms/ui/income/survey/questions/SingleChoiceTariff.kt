package tj.abad.duobtms.ui.income.survey.questions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tj.abad.duobtms.data.remote.model.Tariff
import tj.abad.duobtms.ui.income.survey.Answer
import tj.abad.duobtms.ui.income.survey.IncomeViewModel

@Composable
fun SingleChoiceTariff(
    answer: Answer.TariffAnswer?,
    onAnswerSelected: (Tariff) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IncomeViewModel
) {
    val result by viewModel.result.observeAsState()
    val options by viewModel.tariffList.observeAsState()
    val selected = answer?.answer

    val (selectedOption, onOptionSelected) = remember(answer) { mutableStateOf(selected) }
    val (filteredOptions) = remember { mutableStateOf(options?.filter { v ->
        v.cargoTypeDto!!.id == (result?.get(3) as Answer.CargoTypeAnswer).answer.id &&
        v.warehouseDto!!.id == (result?.get(0) as Answer.WarehouseAnswer).answer.id }) }

    Column(modifier = modifier) {
        filteredOptions?.forEach { text ->
            val onClickHandle = {
                onOptionSelected(text)
                val index = options!!.indexOf(text)
                onAnswerSelected(options!![index])
                Unit
            }
            val optionSelected = text == selectedOption

            val answerBorderColor = if (optionSelected) {
                MaterialTheme.colors.primary.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colors.onSurface.copy(alpha = 0.12f)
            }
            val answerBackgroundColor = if (optionSelected) {
                MaterialTheme.colors.primary.copy(alpha = 0.12f)
            } else {
                MaterialTheme.colors.background
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(
                    width = 1.dp,
                    color = answerBorderColor
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = optionSelected,
                            onClick = onClickHandle
                        )
                        .background(answerBackgroundColor)
                        .padding(vertical = 16.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = text.name
                    )

                    RadioButton(
                        selected = optionSelected,
                        onClick = onClickHandle,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MaterialTheme.colors.primary
                        )
                    )
                }
            }
        }
    }
}