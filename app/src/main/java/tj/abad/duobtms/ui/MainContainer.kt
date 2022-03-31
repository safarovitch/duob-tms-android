package tj.abad.duobtms.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import tj.abad.duobtms.ui.bottomsheet.SheetContent
import tj.abad.duobtms.ui.bottomsheet.SheetExpanded
import tj.abad.duobtms.ui.bottomsheet.ui.BtSettingScreen
import com.google.accompanist.insets.ProvideWindowInsets
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.launch
import tj.abad.duobtms.BaseViewModel
import tj.abad.duobtms.NavGraph
import tj.abad.duobtms.ui.login.LoginPage
import tj.abad.duobtms.ui.model.MainDestinations
import tj.abad.duobtms.ui.theme.DuobTMSTheme

@ExperimentalComposeUiApi
@ExperimentalMaterialApi
@Composable
fun MainContainer(viewModel: BaseViewModel, setBluetooth: () -> Unit) {
    DuobTMSTheme {
//        CompositionLocalProvider(LocalBackDispatcher.provides(onBackPressedDispatcher) ) {
        ProvideWindowInsets(windowInsetsAnimationsEnabled = true) {
            val systemUiController = rememberSystemUiController()
            val navController = rememberNavController()
            val coroutineScope = rememberCoroutineScope()
            val context = LocalContext.current
            // This top level scaffold contains the app drawer, which needs to be accessible
            // from multiple screens. An event to open the drawer is passed down to each
            // screen that needs it.
            val bScaffoldState = rememberBottomSheetScaffoldState(
                bottomSheetState = rememberBottomSheetState(BottomSheetValue.Collapsed)
            )
            val btList by viewModel._btList.observeAsState()
            val scope = rememberCoroutineScope()
            val sheetToggle: () -> Unit = {
                scope.launch {
                    if (bScaffoldState.bottomSheetState.isCollapsed) {
                        setBluetooth.invoke()
                        bScaffoldState.bottomSheetState.expand()
                    } else {
                        bScaffoldState.bottomSheetState.collapse()
                    }
                }
            }
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: MainDestinations.HOME_ROUTE

            val isLoading by viewModel.isLoading.observeAsState(false)
            val userName by viewModel.userName.observeAsState()
            val userImageUrl by viewModel.userImageUrl.observeAsState()
            val isUserLoggedIn by viewModel.isLoggedIn.observeAsState()
            if (isUserLoggedIn == true || isUserLoggedIn == null) {
                SideEffect {
                    systemUiController.setSystemBarsColor(Color.Transparent, darkIcons = false)
                }
                BottomSheetScaffold(
                    scaffoldState = bScaffoldState,
                    drawerContent = {
                        AppDrawer(
                            currentRoute = currentRoute,
                            navigateToHome = { navController.navigate(MainDestinations.HOME_ROUTE) },
                            navigateToLoadingIntoRoad = {
                                navController.navigate(MainDestinations.ROAD_ROUTE + "/false")
                            },
                            navigateToIncomeFromRoad = {
                                navController.navigate(MainDestinations.ROAD_ROUTE + "/true")
                            },
                            navigateToApplications = {
                                navController.navigate(MainDestinations.APPLICATIONS)
                            },
                            closeDrawer = { coroutineScope.launch { bScaffoldState.drawerState.close() } },
                            logoutUser = { viewModel.logOutUser() },
                            syncApp = { viewModel.syncApp(context) },
                            userName = userName ?: "",
                            userImageUrl = userImageUrl ?: ""
                        )
                    },
                    sheetContent = {
                        SheetContent {
                            SheetExpanded {
                                BtSettingScreen(
                                    btList = btList!!,
                                    btPrinterViewModel = hiltViewModel(),
                                    closeSheet = sheetToggle
                                )
                            }
                        }
                    },
                    sheetPeekHeight = 0.dp,
                    sheetElevation = 16.dp
                ) {
                    NavGraph(
                        navController = navController,
                        scaffoldState = bScaffoldState,
                        openSheet = sheetToggle
                    )
                    LoadingDialog(
                        openDialog = isLoading!!
                    )
                }
            } else {
                SideEffect {
                    systemUiController.setSystemBarsColor(Color.Transparent, darkIcons = true)
                }
                LoginPage(loginViewModel = hiltViewModel())
                LoadingDialog(
                    openDialog = isLoading!!
                )
            }

        }
//        }
    }
}

@Composable
fun LoadingDialog(
    openDialog: Boolean
) {
    MaterialTheme {
        if (openDialog) {
            Column(modifier = Modifier.fillMaxSize()) {
                AlertDialog(
                    properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
                    buttons = {},
                    onDismissRequest = {},
                    text = {
                        CircularProgressIndicator()
                    }
                )
            }
        }

    }
}