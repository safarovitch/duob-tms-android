package tj.abad.duobtms

import androidx.compose.material.BottomSheetScaffoldState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.livedata.observeAsState
import kotlinx.coroutines.launch
import tj.abad.duobtms.ui.home.HomeScreen
import tj.abad.duobtms.ui.income.cargo.CargoEditPage
import tj.abad.duobtms.ui.income.cargo.CargoPage
import tj.abad.duobtms.ui.income.income.IncomePage
import tj.abad.duobtms.ui.income.list.IncomeListPage
import tj.abad.duobtms.ui.model.MainDestinations
import tj.abad.duobtms.ui.outcome.ApplicationListPage
import tj.abad.duobtms.ui.outcome.application.ApplicationCargosPage
import tj.abad.duobtms.ui.outcome.application.ClientPage
import tj.abad.duobtms.ui.road.RoadListPage
import tj.abad.duobtms.ui.road.income.IncomeFromRoadPage
import tj.abad.duobtms.ui.road.loading.RoadLoadingPage

@ExperimentalComposeUiApi
@ExperimentalMaterialApi
@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    scaffoldState: BottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    startDestination: String = MainDestinations.HOME_ROUTE,
    openSheet: () -> Unit
) {
    val actions = remember(navController) { MainActions(navController) }
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(MainDestinations.HOME_ROUTE) {
            val homeViewModel = hiltViewModel<BaseViewModel>()
            val userName by homeViewModel.userName.observeAsState()
            val syncStatus by homeViewModel.syncStateLiveData.observeAsState(tj.abad.duobtms.data.local.model.SyncState.IDLE)
            HomeScreen(
                onNavigateToIncomeCargo = actions.navigateToIncomeCargo,
                onNavigateToApplications = actions.navigateToApplications,
                onNavigateToRoadLoading = actions.navigateToRoadLoading,
                onNavigateToIncomeFromRoad = actions.navigateToIncomeFromRoad,
                onNavigateToSync = { 
                    android.util.Log.d("NavGraph", "Sync button clicked")
                    homeViewModel.syncApp(context) 
                },
                onNavigateToLogout = { 
                    android.util.Log.d("NavGraph", "Logout button clicked")
                    homeViewModel.logOutUser() 
                },
                userName = userName ?: "",
                syncStatus = syncStatus
            )
        }

        composable(MainDestinations.INCOME_ROUTE) {
            IncomePage(
                viewModel = hiltViewModel(),
                onBackPressed = actions.upPress,
                openSheet = openSheet
            )
        }

        composable(MainDestinations.INCOME_LIST_ROUTE) {
            IncomeListPage(
                listViewModel = hiltViewModel(),
                onBackPressed = actions.upPress,
                addNewIncome = actions.navigateToIncomeCreation,
                navigateToCargo = actions.navigateToCargo
            )
        }

        composable(MainDestinations.APPLICATIONS) {
            ApplicationListPage(
                listViewModel = hiltViewModel(),
                onBackPressed = actions.upPress,
                addNewApplication = actions.navigateToCreateApplication,
                navigateToApplicationDetail = actions.navigateToApplicationCargosPage
            )
        }

        composable(MainDestinations.APPLICATIONS + "/client") {
            ClientPage(
                viewModel = hiltViewModel(),
                navigateToApplicationCargo = actions.navigateToApplicationCargosPage,
                onBackPressed = actions.upPress
            )
        }

        composable(
            MainDestinations.APPLICATION_CLIENT + "/{clientId}",
            arguments = listOf(
                navArgument("clientId") { type = NavType.LongType },
                navArgument("applicationId") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            val applicationId = it.arguments?.getString("applicationId")
            val clientId = it.arguments?.getLong("clientId")
            if (clientId != null) {
                ApplicationCargosPage(
                    applicationCargoViewModel = hiltViewModel(),
                    onBackPressed = actions.upPress,
                    clientId = clientId,
                    applicationId = applicationId
                )
            }
        }
        
        composable(
            MainDestinations.APPLICATION_CLIENT + "/{clientId}/{applicationId}",
            arguments = listOf(
                navArgument("clientId") { type = NavType.LongType },
                navArgument("applicationId") { type = NavType.StringType }
            )
        ) {
            val applicationId = it.arguments?.getString("applicationId")
            val clientId = it.arguments?.getLong("clientId")
            if (clientId != null) {
                ApplicationCargosPage(
                    applicationCargoViewModel = hiltViewModel(),
                    onBackPressed = actions.upPress,
                    clientId = clientId,
                    applicationId = applicationId
                )
            }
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
                navigateToCargo = actions.navigateToEditCargo,
                barcode = it.arguments?.getString("barcode") ?: ""
            )
        }

        composable(
            MainDestinations.CARGO_EDIT_ROUTE + "/{barcode}",
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) {
            CargoEditPage(
                listViewModel = hiltViewModel(),
                onBackPressed = actions.upPress,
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
    val navigateToCreateApplication: () -> Unit = {
        navController.navigate(MainDestinations.APPLICATIONS + "/client")
    }

    val navigateToApplicationCargosPage: (Long?, String?) -> Unit = { clientId, applicationId ->
        if (clientId != null) {
            val route = if (applicationId != null) {
                "${MainDestinations.APPLICATION_CLIENT}/${clientId}/${applicationId}"
            } else {
                "${MainDestinations.APPLICATION_CLIENT}/${clientId}"
            }
            navController.navigate(route) {
                popUpTo(MainDestinations.APPLICATIONS)
            }
        }
    }

    val navigateToIncomeCargoFromRoad: (Long) -> Unit = { roadId: Long ->
        navController.navigate("${MainDestinations.INCOME_CARGO_FROM_ROAD}/$roadId")
    }

    val navigateToLoadCargo: (Long) -> Unit = { roadId: Long ->
        navController.navigate("${MainDestinations.LOAD_CARGO_INTO_ROAD}/$roadId")
    }

    val navigateToCargo: (String) -> Unit = { barcode: String ->
        navController.navigate("${MainDestinations.CARGO_ROUTE}/$barcode")
    }

    val navigateToEditCargo: (String) -> Unit = { barcode: String ->
        navController.navigate("${MainDestinations.CARGO_EDIT_ROUTE}/$barcode")
    }

    val navigateToIncomeCargo: () -> Unit = {
        android.util.Log.d("NavGraph", "navigateToIncomeCargo called")
        navController.navigate(MainDestinations.INCOME_LIST_ROUTE)
    }
    
    val navigateToIncomeCreation: () -> Unit = {
        android.util.Log.d("NavGraph", "navigateToIncomeCreation called")
        navController.navigate(MainDestinations.INCOME_ROUTE)
    }
    
    val navigateToApplications: () -> Unit = {
        android.util.Log.d("NavGraph", "navigateToApplications called")
        navController.navigate(MainDestinations.APPLICATIONS)
    }
    
    val navigateToRoadLoading: () -> Unit = {
        android.util.Log.d("NavGraph", "navigateToRoadLoading called")
        navController.navigate(MainDestinations.ROAD_ROUTE + "/false")
    }
    
    val navigateToIncomeFromRoad: () -> Unit = {
        android.util.Log.d("NavGraph", "navigateToIncomeFromRoad called")
        navController.navigate(MainDestinations.ROAD_ROUTE + "/true")
    }
    
    
    val upPress: () -> Unit = {
        navController.navigateUp()
    }
}