package tj.abad.duobtms

import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import tj.abad.duobtms.ui.income.list.IncomeListPage
import tj.abad.duobtms.ui.income.survey.IncomePage
import tj.abad.duobtms.ui.model.MainDestinations

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    scaffoldState: ScaffoldState = rememberScaffoldState(),
    startDestination: String = MainDestinations.HOME_ROUTE,
    openSheet: () -> Unit
) {
    val actions = remember(navController) { MainActions(navController) }
    val coroutineScope = rememberCoroutineScope()
    val openDrawer: () -> Unit = { coroutineScope.launch { scaffoldState.drawerState.open() } }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(MainDestinations.HOME_ROUTE) {
            IncomeListPage(
                listViewModel = hiltViewModel(),
                btPrinterViewModel = hiltViewModel(),
                openDrawer = openDrawer,
                openSheet = openSheet
            )
        }

        composable(MainDestinations.INCOME_ROUTE) {
            IncomePage(
                viewModel = hiltViewModel(),
                onBackPressed = actions.upPress,
                tedt = hiltViewModel()
            )
        }
//        composable(MainDestinations.INTERESTS_ROUTE) {
//            InterestsScreen(
//                interestsRepository = appContainer.interestsRepository,
//                openDrawer = openDrawer
//            )
//        }
//        composable("${MainDestinations.ARTICLE_ROUTE}/{$ARTICLE_ID_KEY}") { backStackEntry ->
//            ArticleScreen(
//                postId = backStackEntry.arguments?.getString(ARTICLE_ID_KEY),
//                onBack = actions.upPress,
//                postsRepository = appContainer.postsRepository
//            )
//        }
    }
}
/**
 * Models the navigation actions in the app.
 */
class MainActions(navController: NavHostController) {
//    val navigateToArticle: (String) -> Unit = { postId: String ->
//        navController.navigate("${MainDestinations.ARTICLE_ROUTE}/$postId")
//    }
    val upPress: () -> Unit = {
        navController.navigateUp()
    }
}
sealed class NavScreens(val route: String) {
    object MAIN : NavScreens("main")
    object LOGIN : NavScreens("login")
}

//@Composable
//fun NavGraph(startDestination: NavScreens = NavScreens.MAIN) {
//    val navController = rememberNavController()
//    val actions = remember(navController) { MainActions(navController) }
//    val selectedTab = remember { mutableStateOf(BottomNavTabs.LIST) }
//    NavHost(navController = navController, startDestination = startDestination.route) {
//        composable(
//            route = NavScreens.MAIN.route
//        ) { NavScreen(actions = actions, selectedTab) }
//        composable(
//            route = NavScreens.LOGIN.route
//        ) { LoginPage(loginViewModel = hiltViewModel(), actions) }
//    }
//
//}

//// NavTabs
//enum class BottomNavTabs(val label: String, val icon: Int) {
//    LIST("Character", R.drawable.ic_launcher_background),
//    FAVORITE("Favorite", R.drawable.ic_launcher_foreground),
//}
//
//@Composable
//fun NavScreen(
//    actions: MainActions,
//    selectedTab: MutableState<BottomNavTabs>
//) {
//    Scaffold(
//        bottomBar = {
//            BottomNavigation(
//                modifier = Modifier.navigationBarsPadding(),
//                backgroundColor = MaterialTheme.colors.background
//            ) {
//                for (tab in BottomNavTabs.values()) {
//                    BottomNavigationItem(
//                        selected = selectedTab.value == tab,
//                        onClick = {
//                            if (selectedTab.value == tab) return@BottomNavigationItem
//                            selectedTab.value = tab
//                        },
//                        icon = {
//                            Icon(
//                                painterResource(id = tab.icon),
//                                contentDescription = tab.label
//                            )
//                        },
//                        unselectedContentColor = Color.LightGray,
//                        selectedContentColor = MaterialTheme.colors.primaryVariant,
//                    )
//                }
//            }
//        },
//    ) {
//        val modifier = Modifier.padding(it)
//        when (selectedTab.value) {
//            BottomNavTabs.LIST -> IncomePage(
//                hiltViewModel(),
//                actions.moveToLogin,
//                "HEEY, How are you?",
//
////                actions.moveDetail,
////                modifier
//            )
//            BottomNavTabs.FAVORITE -> {
//
//            }
//        }
//    }
////    }
//    backHandler(
//        enabled = selectedTab.value != BottomNavTabs.LIST,
//        onBack = { selectedTab.value = BottomNavTabs.LIST }
//    )
//}
//
//class MainActions(navController: NavHostController) {
//
//    val moveDetail: (screen: NavScreens) -> Unit = {
//        navController.navigate(it.route)
//    }
//
//    val moveToLogin: (screen: NavScreens) -> Unit = {
//        navController.navigate(NavScreens.LOGIN.route) {
//            popUpTo(it.route) {
//                inclusive = true
//            }
//        }
//    }
//}