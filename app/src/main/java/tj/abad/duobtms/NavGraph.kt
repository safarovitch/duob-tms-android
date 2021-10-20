package tj.abad.duobtms

import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navArgument
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import tj.abad.duobtms.ui.income.cargo.CargoPage
import tj.abad.duobtms.ui.income.list.IncomeListPage
import tj.abad.duobtms.ui.income.income.IncomePage
import tj.abad.duobtms.ui.model.MainDestinations
import tj.abad.duobtms.ui.road.RoadListPage
import tj.abad.duobtms.ui.road.income.IncomeFromRoadPage
import tj.abad.duobtms.ui.road.loading.RoadLoadingPage

@ExperimentalMaterialApi
@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    scaffoldState: BottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    startDestination: String = MainDestinations.HOME_ROUTE,
    openSheet: () -> Unit
) {
    val actions = remember(navController) { MainActions(navController) }
    val coroutineScope = rememberCoroutineScope()
    val openDrawer: () -> Unit = {
        coroutineScope.launch {
            scaffoldState.drawerState.open()
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(MainDestinations.HOME_ROUTE) {
            IncomeListPage(
                listViewModel = hiltViewModel(),
                openDrawer = openDrawer,
                addNewIncome = actions.navigateToIncomeCargo,
                navigateToCargo = actions.navigateToCargo
            )
        }

        composable(MainDestinations.INCOME_ROUTE) {
            IncomePage(
                viewModel = hiltViewModel(),
                onBackPressed = actions.upPress,
                openSheet = openSheet
            )
        }

        composable(
            MainDestinations.CARGO_ROUTE + "/{barcode}",
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) {
            CargoPage(
                listViewModel = hiltViewModel(),
                btPrinterViewModel = hiltViewModel(),
                onBackPressed = actions.upPress,
                openSheet = openSheet,
                barcode = it.arguments?.getString("barcode") ?: ""
            )
        }

        composable(
            MainDestinations.ROAD_ROUTE + "/{isIncome}",
            arguments = listOf(navArgument("isIncome") { type = NavType.BoolType })
        ) {
            RoadListPage(
                listViewModel = hiltViewModel(),
                onBackPressed = actions.upPress,
                navigateToLoadingCargo = actions.navigateToLoadCargo,
                navigateToIncomeCargo = actions.navigateToIncomeCargoFromRoad,
                isIncome = it.arguments?.getBoolean("isIncome")!!
            )
        }

        composable(
            MainDestinations.LOAD_CARGO_INTO_ROAD + "/{roadId}",
            arguments = listOf(navArgument("roadId") { type = NavType.LongType })
        ) {
            RoadLoadingPage(
                roadId = it.arguments?.getLong("roadId")!!,
                roadLoadingViewModel = hiltViewModel(),
                onBackPressed = actions.upPress
            )
        }

        composable(
            MainDestinations.INCOME_CARGO_FROM_ROAD + "/{roadId}",
            arguments = listOf(navArgument("roadId") { type = NavType.LongType })
        ) {
            IncomeFromRoadPage(
                roadId = it.arguments?.getLong("roadId")!!,
                incomeFromRoadViewModel = hiltViewModel(),
                onBackPressed = actions.upPress
            )
        }


    }
}

/**
 * Models the navigation actions in the app.
 */
class MainActions(navController: NavHostController) {
    val navigateToIncomeCargoFromRoad: (Long) -> Unit = { roadId: Long ->
        navController.navigate("${MainDestinations.INCOME_CARGO_FROM_ROAD}/$roadId")
    }

    val navigateToLoadCargo: (Long) -> Unit = { roadId: Long ->
        navController.navigate("${MainDestinations.LOAD_CARGO_INTO_ROAD}/$roadId")
    }

    val navigateToCargo: (String) -> Unit = { barcode: String ->
        navController.navigate("${MainDestinations.CARGO_ROUTE}/$barcode")
    }
    val navigateToIncomeCargo: () -> Unit = {
        navController.navigate(MainDestinations.INCOME_ROUTE)
    }
    val upPress: () -> Unit = {
        navController.navigateUp()
    }
}