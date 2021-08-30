package tj.abad.duobtms

import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navArgument
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.insets.navigationBarsPadding
import tj.abad.duobtms.login.LoginPage
import tj.abad.duobtms.utils.backHandler

sealed class NavScreens(val route: String) {
    object MAIN : NavScreens("main")
    object LOGIN : NavScreens("login")
}

@Composable
fun NavGraph(startDestination: NavScreens = NavScreens.MAIN) {
    val navController = rememberNavController()
    val actions = remember(navController) { MainActions(navController) }
    val selectedTab = remember { mutableStateOf(BottomNavTabs.LIST) }
    NavHost(navController = navController, startDestination = startDestination.route) {
        composable(
            route = NavScreens.MAIN.route
        ) { NavScreen(actions = actions, selectedTab) }
        composable(
            route = NavScreens.LOGIN.route
        ) { LoginPage(loginViewModel = hiltViewModel(), actions) }
    }

}

// NavTabs
enum class BottomNavTabs(val label: String, val icon: Int) {
    LIST("Character", R.drawable.ic_launcher_background),
    FAVORITE("Favorite", R.drawable.ic_launcher_foreground),
}

@Composable
fun NavScreen(
    actions: MainActions,
    selectedTab: MutableState<BottomNavTabs>
) {
    Scaffold(
        bottomBar = {
            BottomNavigation(
                modifier = Modifier.navigationBarsPadding(),
                backgroundColor = MaterialTheme.colors.background
            ) {
                for (tab in BottomNavTabs.values()) {
                    BottomNavigationItem(
                        selected = selectedTab.value == tab,
                        onClick = {
                            if (selectedTab.value == tab) return@BottomNavigationItem
                            selectedTab.value = tab
                        },
                        icon = {
                            Icon(
                                painterResource(id = tab.icon),
                                contentDescription = tab.label
                            )
                        },
                        unselectedContentColor = Color.LightGray,
                        selectedContentColor = MaterialTheme.colors.primaryVariant,
                    )
                }
            }
        },
    ) {
        val modifier = Modifier.padding(it)
        when (selectedTab.value) {
            BottomNavTabs.LIST -> Greeting(
                hiltViewModel(),
                actions.moveToLogin,
                "HEEY, How are you?",

//                actions.moveDetail,
//                modifier
            )
            BottomNavTabs.FAVORITE -> {

            }
        }
    }
//    }
    backHandler(
        enabled = selectedTab.value != BottomNavTabs.LIST,
        onBack = { selectedTab.value = BottomNavTabs.LIST }
    )
}

class MainActions(navController: NavHostController) {

    val moveDetail: (screen: NavScreens) -> Unit = {
        navController.navigate(it.route)
    }

    val moveToLogin: (screen: NavScreens) -> Unit = {
        navController.navigate(NavScreens.LOGIN.route) {
            popUpTo(it.route) {
                inclusive = true
            }
        }
    }
}