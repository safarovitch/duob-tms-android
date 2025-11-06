package tj.abad.duobtms.ui.outcome.application

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import android.widget.Toast
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.Client
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.components.ShimmerClientCard
import tj.abad.duobtms.ui.income.income.Answer
import tj.abad.duobtms.ui.income.income.IncomeViewModel

@Composable
fun ClientPage(
    navigateToApplicationCargo: (Long?, String?) -> Unit,
    modifier: Modifier = Modifier,
    onBackPressed: () -> Unit,
    viewModel: ClientViewModel
) {
    val options by viewModel.clients.observeAsState()
    val isLoading by viewModel.isLoading.observeAsState(false)
    val focusMng = LocalFocusManager.current
    val context = LocalContext.current

    val (selectedOption, onOptionSelected) = remember { mutableStateOf<Client?>(null) }
    val (searchTxt, onSearchTxtChanged) = remember { mutableStateOf("") }
    val (searchedOptions, onOptionsSearched) = remember { mutableStateOf<List<Client>?>(null) }

    LaunchedEffect(options) {
        if (options != null) {
            if (searchTxt.isEmpty()) {
                onOptionsSearched(options)
            }
        }
    }

    Scaffold(
        topBar = {
            InsetAwareTopAppBar(
                title = { Text(stringResource(id = R.string.application_client)) },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.close)
                        )
                    }
                }
            )

        }
    ) {
        LazyColumn(modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 0.dp)) {
            item {
                LaunchedEffect(searchTxt) {
                    if (searchTxt.isNotEmpty()) {
                        val results = viewModel.returnNewClients(searchTxt)
                        onOptionsSearched(results)
                    } else {
                        onOptionsSearched(options ?: emptyList())
                    }
                }
                
                OutlinedTextField(
                value = searchTxt,
                onValueChange = {
                    onSearchTxtChanged(it)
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
                    val filtered = options?.filter { v -> v.code.contains(searchTxt, true) } ?: emptyList()
                    onOptionsSearched(filtered)
                    focusMng.clearFocus()
                })

            ) }
            if (isLoading) {
                items(5) { // Show 5 shimmer cards while loading
                    ShimmerClientCard()
                }
            } else {
                val displayOptions = searchedOptions ?: options ?: emptyList()
                items(displayOptions) {
                    text ->
                        val onClickHandle = {
                            onOptionSelected(text)
                            if (text.id != null) {
                                navigateToApplicationCargo(text.id, null)
                            } else {
                                Toast.makeText(context, "Ошибка: у клиента отсутствует ID", Toast.LENGTH_SHORT).show()
                            }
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
    }
}