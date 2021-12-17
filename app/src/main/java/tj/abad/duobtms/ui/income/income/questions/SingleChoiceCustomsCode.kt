package tj.abad.duobtms.ui.income.income.questions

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
import tj.abad.duobtms.data.remote.model.CustomsCode
import tj.abad.duobtms.ui.income.income.Answer
import tj.abad.duobtms.ui.income.income.IncomeViewModel

@Composable
fun SingleChoiceCustomsCode(
    answer: Answer.CustomsCodeAnswer?,
    onAnswerSelected: (CustomsCode) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IncomeViewModel
) {
    val result by viewModel.result.observeAsState()
    val options by viewModel.customsCodeList.observeAsState()
    var selected = answer?.answer
    val warehouseId by viewModel.warehouseId.observeAsState()
    val (filteredOptions) = remember {
        mutableStateOf(options?.filter { v ->
            v.productId == if (warehouseId != 0L) (result?.get(
                4
            ) as Answer.ProductAnswer).answer.id else (result?.get(5) as Answer.ProductAnswer).answer.id
        })
    }
    filteredOptions?.forEach {
        if (it.defaultValue && selected == null) {
            selected = it
            onAnswerSelected(it)
        }
    }
    val (selectedOption, onOptionSelected) = remember(answer) { mutableStateOf(selected) }

    Column(modifier = modifier) {
        filteredOptions?.forEach { text ->
            val onClickHandle = {
                onOptionSelected(text)
                val index = filteredOptions.indexOf(text)
                onAnswerSelected(filteredOptions[index])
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
                        text = text.code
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