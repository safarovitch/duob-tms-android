package tj.abad.duobtms.ui.income.income.questions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.Product
import tj.abad.duobtms.ui.income.income.Answer
import tj.abad.duobtms.ui.income.income.IncomeViewModel

var isClicked = 0

@Composable
fun SingleChoiceProduct(
    answer: Answer.ProductAnswer?,
    onAnswerSelected: (Product) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IncomeViewModel
) {
    val options by viewModel.productList.observeAsState()
    val focusMng = LocalFocusManager.current
    var selected = answer?.answer
    var optionSelected: Boolean
    options?.forEach {
        if (it.defaultValue && selected == null) {
            selected = it
            onAnswerSelected(it)
        }
    }
    val (selectedOption, onOptionSelected) = remember(answer) { mutableStateOf(selected) }
    val (searchTxt, onSearchTxtChanged) = remember { mutableStateOf("") }
    val (searchedOptions, onOptionsSearched) = remember { mutableStateOf(options) }


    Column(modifier = modifier) {
        OutlinedTextField(
            value = searchTxt,
            onValueChange = {
                onSearchTxtChanged(it)
                onOptionsSearched(options?.filter { v -> v.name.contains(it, true) })
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.search_icon),
                    contentDescription = "",
                    tint = Color.Gray
                )
            },
            placeholder = { Text(text = "Поиск") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                onOptionsSearched(options?.filter { v -> v.name.contains(searchTxt, true) })
                focusMng.clearFocus()
            })

        )
        searchedOptions?.forEach { text ->
            val onClickHandle = {
                isClicked++
                onOptionSelected(text)
                val index = options!!.indexOf(text)
                onAnswerSelected(options!![index])
                Unit
            }
            optionSelected = text == selectedOption

            val answerBorderColor = if (optionSelected/* || (!optionSelected && text.defaultValue && isClicked == 0)*/) {
                MaterialTheme.colors.primary.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colors.onSurface.copy(alpha = 0.12f)
            }
            val answerBackgroundColor = if (optionSelected /*|| (!optionSelected && text.defaultValue && isClicked == 0)*/) {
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
                            selected = /*if(isClicked == 0) text.defaultValue else*/ optionSelected,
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
                        selected = /*if(isClicked == 0) text.defaultValue else*/ optionSelected,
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