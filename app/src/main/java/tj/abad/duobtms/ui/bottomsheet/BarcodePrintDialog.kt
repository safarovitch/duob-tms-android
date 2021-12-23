package tj.abad.duobtms.ui.bottomsheet

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import tj.abad.duobtms.R

@Composable
fun BarcodePrinterDialog(
    openDialog: MutableState<Boolean>,
    printCount: MutableState<TextFieldValue>,
    printConfirmed: MutableState<Boolean>
) {
    val context = LocalContext.current
    MaterialTheme {
        Column {

            if (openDialog.value) {
                var isError = false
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
                                isError =
                                    it.text.toIntOrNull() == null || it.text.toIntOrNull()!! !in 1..6 || it.text.toIntOrNull()!!
                                        .toDouble() != it.text.toDoubleOrNull()
                                printCount.value = it
                            },
                            isError = isError,
                            label = { Text(text = "1") },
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
                                if (!isError) {
                                    openDialog.value = false
                                    printConfirmed.value = true
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Введите цифру от 1-6",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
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
    val context = LocalContext.current
    MaterialTheme {
        Column {
            val openDialog = remember { mutableStateOf(false) }
//            val printCount = remember { mutableStateOf(TextFieldValue()) }
            Button(
                onClick = {
                    openDialog.value = true
                }, modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(text = stringResource(id = R.string.print_barcode))
            }

            if (openDialog.value) {
                var isError = false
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
                                isError =
                                    it.text.toIntOrNull() == null || it.text.toIntOrNull()!! !in 1..6 || it.text.toIntOrNull()!!
                                        .toDouble() != it.text.toDoubleOrNull()
                                printCount.value = it
                            },
                            isError = isError,
                            label = { Text(text = "1") },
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
                                if (!isError) {
                                    openDialog.value = false
                                    printConfirmed.value = true
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Введите цифру от 1-6",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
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