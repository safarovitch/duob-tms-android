package tj.abad.duobtms.ui.bottomsheet.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tj.abad.duobtms.device.DeviceModel
import tj.abad.duobtms.ui.income.income.QuestionTitle

@Composable
fun TopSection(onSelectDevice: (DeviceModel) -> Unit, btList: List<DeviceModel>) {
    val (selectedOption, onOptionSelected) = remember { mutableStateOf<DeviceModel?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp)
    ) {
        item {
            QuestionTitle("Выберите устройство")
            Spacer(modifier = Modifier.height(24.dp))
            Column {
                btList.forEach { text ->
                    val onClickHandle = {
                        onOptionSelected(text)
                        onSelectDevice(text)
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
                                text = """
                    ${text.name}
                    ${text.address}
                    """.trimIndent()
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
    }
}