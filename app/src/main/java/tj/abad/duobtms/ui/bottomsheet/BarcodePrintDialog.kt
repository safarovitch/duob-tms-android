package tj.abad.duobtms.ui.bottomsheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import tj.abad.duobtms.R

@Composable
fun BarcodePrinterDialog(
    printCount: MutableState<TextFieldValue>,
    printConfirmed: MutableState<Boolean>
) {
    MaterialTheme {
        Column {
            val openDialog = remember { mutableStateOf(false) }
//            val printCount = remember { mutableStateOf(TextFieldValue()) }
            Button(onClick = {
                openDialog.value = true
            }) {
                Icon(
                    modifier = Modifier,
                    imageVector = Icons.Filled.Print,
                    contentDescription = stringResource(id = R.string.print_barcode),
                    tint = Color.White
                )
            }

            if (openDialog.value) {

                AlertDialog(
                    onDismissRequest = {
                        openDialog.value = false
                    },
                    title = {
                        Text(text = "Введите количество штрихкодов")
                    },
                    text = {
                        OutlinedTextField(
                            value = printCount.value,
                            onValueChange = {
                                printCount.value = it
                            },
                            label = { Text(text = "Печать") },
                            placeholder = { Text(text = "Введите количество штрихкодов") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            trailingIcon = {
                                Text(text = "шт")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                printConfirmed.value = true
                            }) {
                            Text("Печатать")
                        }
                    },
                    dismissButton = {
                        Button(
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

@Composable
fun BarcodePrinterDialog2(
    printCount: MutableState<TextFieldValue>,
    printConfirmed: MutableState<Boolean>
) {
    MaterialTheme {
        Column {
            val openDialog = remember { mutableStateOf(false) }
//            val printCount = remember { mutableStateOf(TextFieldValue()) }
            Button(onClick = {
                openDialog.value = true
            }, modifier = Modifier
                .weight(1f)
                .height(48.dp)) {
                Text(text = stringResource(id = R.string.print_barcode))
            }

            if (openDialog.value) {

                AlertDialog(
                    onDismissRequest = {
                        openDialog.value = false
                    },
                    title = {
                        Text(text = "Введите количество штрихкодов")
                    },
                    text = {
                        OutlinedTextField(
                            value = printCount.value,
                            onValueChange = {
                                printCount.value = it
                            },
                            label = { Text(text = "Печать") },
                            placeholder = { Text(text = "Введите количество штрихкодов") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            trailingIcon = {
                                Text(text = "шт")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                printConfirmed.value = true
                            }) {
                            Text("Печатать")
                        }
                    },
                    dismissButton = {
                        Button(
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