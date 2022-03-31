package tj.abad.duobtms.ui.income.cargo

import android.view.KeyCharacterMap
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.android.decode.BarcodeManager
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.CargoDimensionsModel
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.income.income.questions.onPreviewKeyEventResponse
import tj.abad.duobtms.ui.income.list.IncomeListViewModel
import tj.abad.duobtms.utils.supportWideScreen

@ExperimentalComposeUiApi
@Composable
fun CargoEditPage(
    barcode: String,
    listViewModel: IncomeListViewModel,
    onBackPressed: () -> Unit
) {
//    val context = LocalContext.current
//    val incomeCargo by remember {
//        mutableStateOf(listViewModel.getIncomeCargoByBarcode(barcode))
//    }
//    val focusMng = LocalFocusManager.current
//    val keyboardController = LocalSoftwareKeyboardController.current
//    val isKeyBoardExist = KeyCharacterMap.deviceHasKey(BarcodeManager.KEYCODE_BARCODE)
//
//
//    val cWeight = remember { mutableStateOf(incomeCargo?.weightCargo.toString()) }
//    val cLength = remember { mutableStateOf(incomeCargo?.lengthCargo.toString()) }
//    val cWidth = remember { mutableStateOf(incomeCargo?.widthCargo.toString()) }
//    val cHeight = remember { mutableStateOf(incomeCargo?.heightCargo.toString()) }
//
//    Surface(modifier = Modifier.supportWideScreen()) {
//        Scaffold(
//            topBar = {
//                InsetAwareTopAppBar(
//                    title = { Text(stringResource(id = R.string.income_edit)) },
//                    navigationIcon = {
//                        IconButton(onClick = onBackPressed) {
//                            Icon(
//                                imageVector = Icons.Filled.ArrowBack,
//                                contentDescription = stringResource(id = R.string.close)
//                            )
//                        }
//                    }
//                )
//            },
//            content = { innerPadding ->
//                val modifier = Modifier.padding(innerPadding)
//                Column(modifier = modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
//
//                    OutlinedTextField(
//                        value = cWeight.value,
//                        onValueChange = {
//                            cWeight.value = it
//                        },
//                        label = { Text(text = "Вес") },
//                        placeholder = { Text(text = "Введите вес груза") },
//                        singleLine = true,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .onFocusChanged {
//                                if (it.isFocused && isKeyBoardExist) {
//                                    keyboardController?.hide()
//                                }
//                            }
//                            .onPreviewKeyEvent {
//                                if (isKeyBoardExist) onPreviewKeyEventResponse(
//                                    it,
//                                    focusMng
//                                ) else false
//                            },
//                        trailingIcon = {
//                            Text(text = "кг")
//                        },
//                        isError = if (cWeight.value.isNotEmpty()) cWeight.value.toDoubleOrNull() == null else false,
//                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                        keyboardActions = KeyboardActions(onAny = {
//                            focusMng.moveFocus(
//                                FocusDirection.Down
//                            )
//                        })
//                    )
//                    OutlinedTextField(
//                        value = cLength.value,
//                        onValueChange = {
//                            cLength.value = it
//                        },
//                        label = { Text(text = "Длина") },
//                        placeholder = { Text(text = "Введите длину груза") },
//                        singleLine = true,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .onFocusChanged {
//                                if (it.isFocused && isKeyBoardExist) {
//                                    keyboardController?.hide()
//                                }
//                            }
//                            .onPreviewKeyEvent {
//                                if (isKeyBoardExist) onPreviewKeyEventResponse(
//                                    it,
//                                    focusMng
//                                ) else false
//                            },
//                        trailingIcon = {
//                            Text(text = "м")
//                        },
//                        isError = if (cLength.value.isNotEmpty()) cLength.value.toDoubleOrNull() == null else false,
//                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                        keyboardActions = KeyboardActions(onAny = {
//                            focusMng.moveFocus(
//                                FocusDirection.Down
//                            )
//                        })
//                    )
//                    OutlinedTextField(
//                        value = cWidth.value,
//                        onValueChange = {
//                            cWidth.value = it
//                        },
//                        label = { Text(text = "Ширина") },
//                        placeholder = { Text(text = "Введите ширину груза") },
//                        singleLine = true,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .onFocusChanged {
//                                if (it.isFocused && isKeyBoardExist) {
//                                    keyboardController?.hide()
//                                }
//                            }
//                            .onPreviewKeyEvent {
//                                if (isKeyBoardExist) onPreviewKeyEventResponse(
//                                    it,
//                                    focusMng
//                                ) else false
//                            },
//                        trailingIcon = {
//                            Text(text = "м")
//                        },
//                        isError = if (cWidth.value.isNotEmpty()) cWidth.value.toDoubleOrNull() == null else false,
//                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                        keyboardActions = KeyboardActions(onAny = {
//                            focusMng.moveFocus(
//                                FocusDirection.Down
//                            )
//                        })
//                    )
//                    OutlinedTextField(
//                        value = cHeight.value,
//                        onValueChange = {
//                            cHeight.value = it
//                        },
//                        label = { Text(text = "Высота") },
//                        placeholder = { Text(text = "Введите высоту груза") },
//                        singleLine = true,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .onFocusChanged {
//                                if (it.isFocused && isKeyBoardExist) {
//                                    keyboardController?.hide()
//                                }
//                            }
//                            .onPreviewKeyEvent {
//                                if (isKeyBoardExist) onPreviewKeyEventResponse(
//                                    it,
//                                    focusMng
//                                ) else false
//                            },
//                        trailingIcon = {
//                            Text(text = "м")
//                        },
//                        isError = if (cHeight.value.isNotEmpty()) cHeight.value.toDoubleOrNull() == null else false,
//                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                        keyboardActions = KeyboardActions(onAny = {
//                            focusMng.moveFocus(
//                                FocusDirection.Down
//                            )
//                        })
//                    )
//                }
//            },
//
//            bottomBar = {
//                Button(
//                    modifier = Modifier
//                        .height(60.dp)
//                        .fillMaxWidth()
//                        .padding(10.dp),
//                    onClick = {
//                        if (isFormValid(
//                                CargoDimensionsModel(
//                                    cWeight = cWeight.value,
//                                    cHeight = cHeight.value,
//                                    cWidth = cWidth.value,
//                                    cLength = cLength.value
//                                )
//                            )
//                        ) {
//                            listViewModel.editCargo(
//                                barcode, CargoDimensionsModel(
//                                    cWeight = cWeight.value,
//                                    cHeight = cHeight.value,
//                                    cWidth = cWidth.value,
//                                    cLength = cLength.value
//                                )
//                            )
//                            onBackPressed()
//                        } else {
//                            Toast.makeText(context, "Введите цифру от 1-6", Toast.LENGTH_SHORT).show()
//                        }
//                    },
//                ) {
//                    Text(text = stringResource(id = R.string.save))
//                }
//            })
//    }
}

fun isFormValid(dimensionsModel: CargoDimensionsModel): Boolean =
    dimensionsModel.cWeight.toDoubleOrNull() != null
            && dimensionsModel.cLength.toDoubleOrNull() != null
            && dimensionsModel.cWidth.toDoubleOrNull() != null
            && dimensionsModel.cHeight.toDoubleOrNull() != null
