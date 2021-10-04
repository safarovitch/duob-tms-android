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
                onBackPressed = actions.upPress
            )
        }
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