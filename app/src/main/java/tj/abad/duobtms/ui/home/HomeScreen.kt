package tj.abad.duobtms.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tj.abad.duobtms.R

@Composable
fun HomeScreen(
    onNavigateToIncomeCargo: () -> Unit,
    onNavigateToApplications: () -> Unit,
    onNavigateToRoadLoading: () -> Unit,
    onNavigateToIncomeFromRoad: () -> Unit,
    onNavigateToSync: () -> Unit,
    onNavigateToLogout: () -> Unit,
    userName: String = "",
    syncStatus: tj.abad.duobtms.data.local.model.SyncState = tj.abad.duobtms.data.local.model.SyncState.IDLE
) {
    val menuItems = listOf(
        MenuItem(
            title = stringResource(id = R.string.income_cargo_list),
            icon = Icons.Filled.Home,
            color = MaterialTheme.colors.primary,
            onClick = onNavigateToIncomeCargo,
            showBadge = false
        ),
        MenuItem(
            title = stringResource(id = R.string.applications),
            icon = Icons.Filled.SettingsApplications,
            color = MaterialTheme.colors.secondary,
            onClick = onNavigateToApplications,
            showBadge = false
        ),
        MenuItem(
            title = stringResource(id = R.string.road_loading_create),
            icon = Icons.Filled.ListAlt,
            color = Color(0xFF4CAF50),
            onClick = onNavigateToRoadLoading,
            showBadge = false
        ),
        MenuItem(
            title = stringResource(id = R.string.income_from_road),
            icon = Icons.Filled.Download,
            color = Color(0xFF2196F3),
            onClick = onNavigateToIncomeFromRoad,
            showBadge = false
        ),
        MenuItem(
            title = stringResource(id = R.string.sync),
            icon = Icons.Filled.Sync,
            color = Color(0xFFFF9800),
            onClick = onNavigateToSync,
            showBadge = true,
            badgeState = syncStatus
        ),
        MenuItem(
            title = stringResource(id = R.string.logout),
            icon = Icons.Filled.Logout,
            color = Color(0xFFF44336),
            onClick = onNavigateToLogout,
            showBadge = false
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "DuobTMS",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Transport Management System",
                            style = MaterialTheme.typography.caption,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                backgroundColor = MaterialTheme.colors.primary,
                contentColor = Color.White
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background)
                .padding(paddingValues)
        ) {
            // Welcome header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 16.dp, 16.dp, 16.dp),
                elevation = 4.dp,
                shape = RoundedCornerShape(12.dp)
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colors.primary.copy(alpha = 0.1f)
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Добро пожаловать!",
                    style = MaterialTheme.typography.h5,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colors.onSurface
                )
                if (userName.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.subtitle1,
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }

            // Menu tiles
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(menuItems) { item ->
                    MenuTile(
                        title = item.title,
                        icon = item.icon,
                        color = item.color,
                        onClick = item.onClick,
                        showBadge = item.showBadge,
                        badgeState = item.badgeState
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuTile(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    showBadge: Boolean = false,
    badgeState: tj.abad.duobtms.data.local.model.SyncState = tj.abad.duobtms.data.local.model.SyncState.IDLE
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        elevation = 4.dp,
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { 
                    android.util.Log.d("HomeScreen", "MenuTile clicked: $title")
                    onClick() 
                }
                .background(
                    color.copy(alpha = 0.1f)
                )
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = color
                    )
                    // Status badge
                    if (showBadge && badgeState != tj.abad.duobtms.data.local.model.SyncState.IDLE) {
                        val badgeColor = when (badgeState) {
                            tj.abad.duobtms.data.local.model.SyncState.SYNCING -> Color(0xFFFF9800) // Orange
                            tj.abad.duobtms.data.local.model.SyncState.SUCCESS -> Color(0xFF4CAF50) // Green
                            tj.abad.duobtms.data.local.model.SyncState.FAILED -> Color(0xFFF44336) // Red
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .background(badgeColor, androidx.compose.foundation.shape.CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.caption,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colors.onSurface,
                    lineHeight = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class MenuItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit,
    val showBadge: Boolean = false,
    val badgeState: tj.abad.duobtms.data.local.model.SyncState = tj.abad.duobtms.data.local.model.SyncState.IDLE
)
