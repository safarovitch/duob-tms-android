package tj.abad.duobtms.ui.road

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.Road
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun RoadListPage(
    navigateToLoadingCargo: (Long) -> Unit,
    navigateToIncomeCargo: (Long) -> Unit,
    listViewModel: RoadListViewModel,
    onBackPressed: () -> Unit,
    isIncome: Boolean,
    scaffoldState: ScaffoldState = rememberScaffoldState()
) {

    val roadList by listViewModel.roadList.observeAsState()
    val focusMng = LocalFocusManager.current
    val isRefreshing = listViewModel.isRefreshing.observeAsState()
    val swipeState = rememberSwipeRefreshState(isRefreshing = isRefreshing.value!!)

    LaunchedEffect(Unit) {
        listViewModel.getAllRoads(isIncome)
    }

    val (filteredList, onSearch) = remember(roadList) {
        mutableStateOf(roadList)
    }

    val (searchText, onChangeSearch) = remember {
        mutableStateOf("")
    }
    Surface(modifier = Modifier.supportWideScreen()) {
        Scaffold(
            scaffoldState = scaffoldState,
            topBar = {
                InsetAwareTopAppBar(
                    title = { Text(stringResource(id = R.string.road_list)) },
                    navigationIcon = {
                        IconButton(onClick = onBackPressed) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = stringResource(id = R.string.close)
                            )
                        }
                    }
                )
            },
            content = {
                SwipeRefresh(state = swipeState, onRefresh = {
                    listViewModel.isRefreshing.value = true
                    onChangeSearch("")
                    listViewModel.updateRoads(isIncome)
                }) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = {
                                    onChangeSearch(it)
                                    onSearch(roadList?.filter { v ->
                                        v.id.toString().contains(it, true) || v.road.contains(
                                            it,
                                            true
                                        )
                                    })
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.search_icon),
                                        contentDescription = "",
                                        tint = androidx.compose.ui.graphics.Color.Gray
                                    )
                                },
                                placeholder = { Text(text = "Поиск") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    onSearch(roadList?.filter { v ->
                                        v.id.toString()
                                            .contains(searchText, true) || v.road.contains(
                                            searchText,
                                            true
                                        )
                                    })
                                    focusMng.clearFocus()
                                })

                            )
                        }
                        items(filteredList!!) { road ->
                            RoadCard(road = road) {
                                if (isIncome) {
                                    navigateToIncomeCargo(it)
                                } else {
                                    navigateToLoadingCargo(it)
                                }
                            }
                        }
                    }
                }

            }
        )
    }
}

@Composable
fun RoadCard(
    road: Road,
    onClick: (Long) -> Unit
) {
    Card(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth()
            .clickable { onClick(road.id) },
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            val backgroundColor = if (MaterialTheme.colors.isLight) {
                MaterialTheme.colors.onSurface.copy(alpha = 0.04f)
            } else {
                MaterialTheme.colors.onSurface.copy(alpha = 0.06f)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "№" + road.id.toString(), fontWeight = FontWeight.Bold)
                Text(
                    text = road.truckNumber ?: (road.trailerNumber
                        ?: "Частная"),
                    fontSize = 10.sp,
                    modifier = Modifier
                        .background(
                            color = backgroundColor,
                            shape = MaterialTheme.shapes.small
                        )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(
                        color = backgroundColor,
                        shape = MaterialTheme.shapes.small
                    )
            ) {
                Text(
                    text = road.road,
                    style = MaterialTheme.typography.subtitle1,
                    modifier = Modifier
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                )
            }
        }
    }
}