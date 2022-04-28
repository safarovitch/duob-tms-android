package tj.abad.duobtms.ui.bottomsheet

import androidx.compose.foundation.layout.Column
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState

@Composable
fun CargoReturnDialog(
    openDialog: MutableState<Boolean>,
    returnConfirmed: MutableState<Boolean>
) {
    MaterialTheme {
        Column {
            if (openDialog.value) {

                AlertDialog(
                    onDismissRequest = {
                        openDialog.value = false
                    },
                    title = {
                        Text(text = "Вы уверены что хотите вернуть товар ?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                returnConfirmed.value = true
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

@Composable
fun CargoDeleteDialog(
    openDialog: MutableState<Boolean>,
    deleteConfirmed: MutableState<Boolean>
) {
    MaterialTheme {
        Column {
            if (openDialog.value) {

                AlertDialog(
                    onDismissRequest = {
                        openDialog.value = false
                    },
                    title = {
                        Text(text = "Вы уверены что хотите удалить груз?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                deleteConfirmed.value = true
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

@Composable
fun CargoMovementDialog(
    openDialog: MutableState<Boolean>,
    movementConfirmed: MutableState<Boolean>
) {
    MaterialTheme {
        Column {
            if (openDialog.value) {

                AlertDialog(
                    onDismissRequest = {
                        openDialog.value = false
                    },
                    title = {
                        Text(text = "Вы уверены что хотите переместить груз в ваш Склад?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                movementConfirmed.value = true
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