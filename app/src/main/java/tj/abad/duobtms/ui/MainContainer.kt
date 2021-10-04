package tj.abad.duobtms.ui

import androidx.compose.material.Scaffold
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.google.accompanist.insets.ProvideWindowInsets
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.launch
import tj.abad.duobtms.BaseViewModel
import tj.abad.duobtms.NavGraph
import tj.abad.duobtms.ui.login.LoginPage
import tj.abad.duobtms.ui.model.MainDestinations
import tj.abad.duobtms.ui.theme.DuobTMSTheme
import tj.abad.duobtms.utils.LocalBackDispatcher

@Composable
fun MainContainer(viewModel: BaseViewModel) {
    DuobTMSTheme {
//        CompositionLocalProvider(LocalBackDispatcher.provides(onBackPressedDispatcher) ) {
            ProvideWindowInsets {
                val systemUiController = rememberSystemUiController()
                val navController = rememberNavController()
                val coroutineScope = rememberCoroutineScope()
                // This top level scaffold contains the app drawer, which needs to be accessible
                // from multiple screens. An event to open the drawer is passed down to each
                // screen that needs it.
                val scaffoldState = rememberScaffoldState()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: MainDestinations.HOME_ROUTE

                val isUserLoggedIn = viewModel.isLoggedIn.observeAsState()
                if (isUserLoggedIn.value == true) {
                    SideEffect {
                        systemUiController.setSystemBarsColor(Color.Transparent, darkIcons = false)
                    }
                    Scaffold(
                        scaffoldState = scaffoldState,
                        drawerContent = {
                            AppDrawer(
                                currentRoute = currentRoute,
                                navigateToHome = { navController.navigate(MainDestinations.HOME_ROUTE) },
                                navigateToIncome = {
                                    navController.navigate(MainDestinations.INCOME_ROUTE) },
                                closeDrawer = { coroutineScope.launch { scaffoldState.drawerState.close() } },
                                logoutUser = { viewModel.logOutUser() },
                                syncApp = { viewModel.syncApp() }
                            )
                        }
                    ) {
                        NavGraph(
                            navController = navController,
                            scaffoldState = scaffoldState
                        )
                    }
                } else {
                    SideEffect {
                        systemUiController.setSystemBarsColor(Color.Transparent, darkIcons = true)
                    }
                    LoginPage(loginViewModel = hiltViewModel())
                }

            }
//        }
    }
}