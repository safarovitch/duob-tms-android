package tj.abad.duobtms.ui.login

import android.annotation.SuppressLint
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import timber.log.Timber
import tj.abad.duobtms.BaseViewModel
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_USER_LOGGED_IN
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.USER_JWT
import tj.abad.duobtms.domain.model.User
import tj.abad.duobtms.domain.usecase.LoginUserUseCase
import javax.inject.Inject

@HiltViewModel
open class LoginViewModel @Inject constructor(
    private val loginUserUseCase: LoginUserUseCase,
    dataStoreManager: DataStoreManager
) : BaseViewModel(dataStoreManager) {

    init {
        Timber.d("THIS${_isLoggedIn.value.toString()}")
    }

    private val _snackbarState = MutableLiveData(false)
    val snackbarState: LiveData<Boolean> = _snackbarState

//    private val _isLoggedIn = MutableLiveData(false)
//    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading
    fun onLoadingChange(load: Boolean) {
        _loading.value = load
    }

    private val _username = MutableLiveData("")
    val username: LiveData<String> = _username
    fun onNameChange(newName: String) {
        _username.value = newName
    }

    private val _password = MutableLiveData("")
    val password: LiveData<String> = _password
    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }

    fun loginUser(username: String, password: String) {
        _snackbarState.value = false
        loginUserUseCase.execute(username, password)
            .flowOn(Dispatchers.IO)
            .onEach {
                Timber.d("=>>>>>>>>>>>>>>>>>>>>>>>>$it")
                setUserDataToDataStore(it)
                onLoadingChange(false)
            }
            .catch { e ->
                Timber.d("=>>>>>>>>>>>>>>>>>>>>>>>>$e")
                onLoadingChange(false)
                _snackbarState.value = true
            }
            .launchIn(viewModelScope)
    }

    suspend fun setUserDataToDataStore(user: User) {
//        dataStoreManager.storeValue(stringPreferencesKey("user"), user.toString())
        dataStoreManager.storeValue(booleanPreferencesKey(IS_USER_LOGGED_IN), true)
        dataStoreManager.storeValue(stringPreferencesKey(USER_JWT), user.jwt)
        dataStoreManager.storeValue(longPreferencesKey("user_id"), user.userId)
        _isLoggedIn.value = true
//        dataStoreManager.isUserLoggedIn
//            .flowOn(Dispatchers.IO)
//            .onEach { Timber.i("====>>>>>>>>>>${it}") }
//            .catch { e -> e.printStackTrace() }
//            .launchIn(viewModelScope)
//        dataStoreManager.readValue(stringPreferencesKey("user")) {
//            Timber.d((this as User).name)
//        }
    }
}