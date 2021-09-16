package tj.abad.duobtms.ui.login

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.intellij.lang.annotations.JdkConstants
import timber.log.Timber
import tj.abad.duobtms.MainActions
import tj.abad.duobtms.NavScreens
import tj.abad.duobtms.R
import tj.abad.duobtms.ui.login.LoginViewModel
import tj.abad.duobtms.ui.theme.primaryColor
import tj.abad.duobtms.ui.theme.whiteBackground


@Composable
fun LoginPage(loginViewModel: LoginViewModel) {


    Timber.d(loginViewModel.username.observeAsState("").value)
    val usernameValue = loginViewModel.username.observeAsState("")
    val passwordValue = loginViewModel.password.observeAsState("")
    val loading = loginViewModel.loading.observeAsState(false)
    val snackbarState = loginViewModel.snackbarState.observeAsState(false)
    val isLoggedIn = loginViewModel.isLoggedIn.observeAsState(false)

    val passwordVisibility = remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusMng = LocalFocusManager.current

    fun handleLogin() {
        Timber.d(usernameValue.value)
        loginViewModel.onLoadingChange(!loading.value)
        loginViewModel.loginUser(usernameValue.value, passwordValue.value)
    }

    if (snackbarState.value) {
        Toast.makeText(LocalContext.current, "Неверные имя пользователя или пароль.", Toast.LENGTH_LONG).show()
    }

//    if (isLoggedIn.value) {
//        actions.moveDetail.invoke(NavScreens.MAIN)
//    }

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .background(whiteBackground),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .requiredWidthIn(300.dp, 450.dp)
                .fillMaxHeight()
                .padding(5.dp)
                .verticalScroll(rememberScrollState(), enabled = true)

        ) {

            Text(
                text = "Авторизация",
                fontWeight = FontWeight.Bold,
                style = TextStyle(
                    letterSpacing = 2.sp
                ),
                fontSize = 30.sp
            )
            Spacer(modifier = Modifier.padding(20.dp))

            OutlinedTextField(
                value = usernameValue.value,
                onValueChange = { loginViewModel.onNameChange(it) },
                label = { Text(text = "Имя пользователя") },
                placeholder = { Text(text = "Введите имя пользователя") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(0.8f),
                trailingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.person_outlined),
                        contentDescription = "",
                        tint = Color.Gray
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusRequester.requestFocus() })
            )
            OutlinedTextField(
                value = passwordValue.value,
                onValueChange = { loginViewModel.onPasswordChange(it) },
                trailingIcon = {
                    IconButton(onClick = {
                        passwordVisibility.value = !passwordVisibility.value
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.password_eye_outlined),
                            contentDescription = "",
                            tint = if (passwordVisibility.value) primaryColor else Color.Gray
                        )
                    }
                },
                label = { Text("Пароль") },
                placeholder = { Text(text = "Введите пароль") },
                singleLine = true,
                visualTransformation = if (passwordVisibility.value) VisualTransformation.None
                else PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .focusRequester(focusRequester = focusRequester),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                keyboardActions = KeyboardActions(onDone = {
                    focusMng.clearFocus()
                    handleLogin()})

            )

            Spacer(modifier = Modifier.padding(10.dp))
            Button(



                enabled = !loading.value,
                onClick = {handleLogin()},
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(50.dp),
            ) {
                if (loading.value) {
                    CircularProgressIndicator(modifier = Modifier.size(size = 25.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.padding(5.dp))
                }
                Text(text = "Войти", fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.padding(20.dp))
        }

    }
}