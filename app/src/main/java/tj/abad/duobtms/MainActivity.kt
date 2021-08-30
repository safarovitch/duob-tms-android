package tj.abad.duobtms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.google.accompanist.insets.ProvideWindowInsets
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.coroutineScope
import timber.log.Timber
import tj.abad.duobtms.login.LoginPage
import tj.abad.duobtms.ui.theme.DuobTMSTheme
import tj.abad.duobtms.utils.LocalBackDispatcher

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DuobTMSTheme {
                CompositionLocalProvider(LocalBackDispatcher.provides(onBackPressedDispatcher) ) {
                    ProvideWindowInsets {
                        NavGraph()
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(viewModel: BaseViewModel, moveToLogin: (screen: NavScreens) -> Unit, name: String) {
    val isLoggedIn  = viewModel.isLoggedIn.observeAsState()

    viewModel.checkForLoggedIn()
    if (isLoggedIn.value == false) {
        moveToLogin.invoke(NavScreens.MAIN)
    }

    Timber.d("============>>>>>>>>>>++++++++++++++")
    Timber.d(isLoggedIn.value.toString())
    Text(text = "Hello $name!")
    Button(onClick = { viewModel.logOutUser() }) {
        Text(text = "Выйти")
    }
}

//@Preview(showBackground = true)
//@Composable
//fun DefaultPreview() {
//    DuobTMSTheme {
//        Greeting("Android")
//    }
//}