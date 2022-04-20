package tj.abad.duobtms.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.skydoves.landscapist.glide.GlideImage
import tj.abad.duobtms.R
import tj.abad.duobtms.ui.model.BASE_URL
import tj.abad.duobtms.ui.model.MainDestinations

@Composable
fun AppDrawer(
    currentRoute: String,
    navigateToHome: () -> Unit,
    navigateToLoadingIntoRoad: () -> Unit,
    navigateToIncomeFromRoad: () -> Unit,
    navigateToApplications: () -> Unit,
    closeDrawer: () -> Unit,
    logoutUser: () -> Unit,
    syncApp: () -> Unit,
    userName: String,
    userImageUrl: String
) {

    Column(modifier = Modifier.fillMaxSize()) {
        UserAvatar(userName, userImageUrl)
        DrawerButton(
            icon = Icons.Filled.Home,
            label = stringResource(id = R.string.income_cargo_list),
            isSelected = currentRoute == MainDestinations.HOME_ROUTE,
            action = {
                navigateToHome()
                closeDrawer()
            }
        )

        DrawerButton(
            icon = Icons.Filled.SettingsApplications,
            label = stringResource(id = R.string.applications),
            isSelected = currentRoute == MainDestinations.APPLICATIONS,
            action = {
                navigateToApplications()
                closeDrawer()
            }
        )

        DrawerButton(
            icon = Icons.Filled.ListAlt,
            label = stringResource(id = R.string.road_loading_create),
            isSelected = currentRoute == (MainDestinations.ROAD_ROUTE + "/false"),
            action = {
                navigateToLoadingIntoRoad()
                closeDrawer()
            }
        )

        DrawerButton(
            icon = Icons.Filled.ListAlt,
            label = stringResource(id = R.string.income_from_road),
            isSelected = currentRoute == (MainDestinations.ROAD_ROUTE + "/true"),
            action = {
                navigateToIncomeFromRoad()
                closeDrawer()
            }
        )

        DrawerButton(
            icon = Icons.Filled.Logout,
            label = stringResource(id = R.string.logout),
            isSelected = currentRoute == MainDestinations.LOGOUT,
            action = {
                logoutUser()
                closeDrawer()
            }
        )

        DrawerButton(
            icon = Icons.Filled.Sync,
            label = stringResource(id = R.string.sync),
            isSelected = currentRoute == MainDestinations.SYNC,
            action = {
                syncApp()
                closeDrawer()
            }
        )
    }
}

@Composable
private fun UserAvatar(name: String, url: String) {
    Box(
        modifier = Modifier
            .background(color = MaterialTheme.colors.primary.copy(alpha = 0.8f))
            .padding(top = 24.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                elevation = 2.dp
            ) {
                R.drawable.person_filled

//                GlideImage(imageModel = BASE_URL + "employees/image/" + url,
//                    success = {
//                        Image(
//                            bitmap = it.drawable!!.toBitmap().asImageBitmap(),
//                            contentDescription = "",
//                        )
//                    },
//                    failure = {
////                        Image(
////                            painter = painterResource(R.drawable.person_filled),
////                            contentDescription = "",
////                            colorFilter = ColorFilter.tint(color = MaterialTheme.colors.primary.copy(alpha = 0.2f))
////                        )
//                        R.drawable.person_filled
//                    }
//                )

            }

            Text(
                modifier = Modifier,
                text = name,
                style = MaterialTheme.typography.subtitle1,
                color = Color.White
            )
            Spacer(Modifier.height(24.dp))
            Divider(color = MaterialTheme.colors.onSurface.copy(alpha = .2f))
        }

    }
}

@Composable
private fun DrawerButton(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    action: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colors
    val imageAlpha = if (isSelected) {
        1f
    } else {
        0.6f
    }
    val textIconColor = if (isSelected) {
        colors.primary
    } else {
        colors.onSurface.copy(alpha = 0.6f)
    }
    val backgroundColor = if (isSelected) {
        colors.primary.copy(alpha = 0.12f)
    } else {
        Color.Transparent
    }

    val surfaceModifier = modifier
        .padding(start = 8.dp, top = 8.dp, end = 8.dp)
        .fillMaxWidth()
    Surface(
        modifier = surfaceModifier,
        color = backgroundColor,
        shape = MaterialTheme.shapes.small
    ) {
        TextButton(
            onClick = action,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    imageVector = icon,
                    contentDescription = null, // decorative
                    colorFilter = ColorFilter.tint(textIconColor),
                    alpha = imageAlpha
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.body2,
                    color = textIconColor
                )
            }
        }
    }
}