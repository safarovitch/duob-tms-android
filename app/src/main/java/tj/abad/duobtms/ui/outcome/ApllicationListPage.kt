package tj.abad.duobtms.ui.outcome

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import tj.abad.duobtms.R
import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.ui.InsetAwareTopAppBar
import tj.abad.duobtms.utils.supportWideScreen
import java.math.BigDecimal

@Composable
fun ApplicationListPage(
    addNewApplication: () -> Unit,
    navigateToApplicationDetail: (Long?, String?) -> Unit,
    listViewModel: ApplicationViewModel,
    openDrawer: () -> Unit,
    scaffoldState: ScaffoldState = rememberScaffoldState()
) {

    val applicationList by listViewModel.applicationList.observeAsState()

    val isRefreshing = listViewModel.isRefreshing.observeAsState()
    val swipeState = rememberSwipeRefreshState(isRefreshing = isRefreshing.value!!)
    LaunchedEffect(Unit) {
        listViewModel.getAllApplications()
    }
    Surface(modifier = Modifier.supportWideScreen()) {
        Scaffold(
            scaffoldState = scaffoldState,
            topBar = {
                InsetAwareTopAppBar(
                    title = { Text(stringResource(id = R.string.applications)) },
                    navigationIcon = {
                        IconButton(onClick = openDrawer) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = stringResource(id = R.string.close)
                            )
                        }
                    }
                )
            },
            content = {
                SwipeRefresh(state = swipeState, onRefresh = {
                    listViewModel.isRefreshing.postValue(true)
                    listViewModel.updateApplications()
                }) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        items(applicationList!!) { application ->
                            ApplicationCard(application = application) {
                                navigateToApplicationDetail(it.clientId, it.id)
                            }
                        }
                    }
                }

            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = addNewApplication,
                    backgroundColor = MaterialTheme.colors.primary
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(id = R.string.add_income),
                        tint = Color.White
                    )
                }
            }
        )
    }
}

@Composable
fun ApplicationCard(application: Application, onClick: (Application) -> Unit) {
    Column {
        Card(
            modifier = Modifier
                .padding(bottom = 8.dp)
                .fillMaxWidth()
                .clickable { onClick(application) },
            elevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val backgroundColor = if (MaterialTheme.colors.isLight) {
                    MaterialTheme.colors.onSurface.copy(alpha = 0.04f)
                } else {
                    MaterialTheme.colors.onSurface.copy(alpha = 0.06f)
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
                        text = application.clientDto?.code ?: "code",
                        style = MaterialTheme.typography.h5,
                        modifier = Modifier
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    )
                }
                Column {
                    Text(
                        text =  "${application.amount.toBigDecimal().setScale(2, android.icu.math.BigDecimal.ROUND_HALF_EVEN)} $",
                        style = MaterialTheme.typography.h6
                    )
                    Text(
                        text = application.status.description,
                        style = MaterialTheme.typography.body2
                    )
                }
            }
        }
    }
}