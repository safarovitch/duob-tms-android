package tj.abad.duobtms.ui.bottomsheet

import androidx.compose.foundation.layout.Column
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import tj.abad.duobtms.R

@Composable
fun CargoReturnDialog(
    openDialog: MutableState<Boolean>,
    returnConfirmed: MutableState<Boolean>,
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
                        Text(text = "Вы уверены что хотите вернуть товар ?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                returnConfirmed.value = true
                                onClick()
                            }) {
                            Text("Да")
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
fun CargoDeleteDialog(
    openDialog: MutableState<Boolean>,
    deleteConfirmed: MutableState<Boolean>,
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
                        Text(text = "Вы уверены что хотите удалить товар ?")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                openDialog.value = false
                                deleteConfirmed.value = true
                                onClick()
                            }) {
                            Text("Да")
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