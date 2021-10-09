package tj.abad.duobtms.ui.road

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlusOne
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.Road
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.ui.income.list.IncomeCargoCard
import tj.abad.duobtms.ui.income.list.IncomeListViewModel
import tj.abad.duobtms.utils.supportWideScreen

@Composable
fun RoadListPage(
    navigateToLoadingCargo: (Long) -> Unit,
    listViewModel: RoadListViewModel,
    onBackPressed: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState()
) {

    val roadList by listViewModel.roadList.observeAsState()
    val focusMng = LocalFocusManager.current

    LaunchedEffect(Unit) {
        listViewModel.getAllRoads()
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
//                OutlinedTextField(
//                    value = searchText,
//                    onValueChange = {
//                        onChangeSearch(it)
//                        onSearch(roadList?.filter { v -> v.id.toString().contains(it, true) || v.road.contains(it, true) })
//                    },
//                    leadingIcon = {
//                        Icon(
//                            painter = painterResource(id = R.drawable.search_icon),
//                            contentDescription = "",
//                            tint = androidx.compose.ui.graphics.Color.Gray
//                        )
//                    },
//                    placeholder = { Text(text = "Поиск") },
//                    singleLine = true,
//                    modifier = Modifier
//                        .fillMaxWidth(),
//                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
//                    keyboardActions = KeyboardActions(onSearch = {
//                        onSearch(roadList?.filter { v -> v.id.toString().contains(searchText, true) || v.road.contains(searchText, true) })
//                        focusMng.clearFocus()
//                    })
//
//                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    items(filteredList!!) { road ->
                        RoadCard(road = road){
                            navigateToLoadingCargo(it)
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
                    text = road.truckNumber,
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