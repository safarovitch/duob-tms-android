package tj.abad.duobtms

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_USER_LOGGED_IN
import javax.inject.Inject

@HiltViewModel
open class BaseViewModel @Inject constructor(private val dataStoreManager: DataStoreManager) :
    ViewModel() {

    private val _isLoggedIn = MutableLiveData<Boolean>()
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    fun logOutUser() {
        viewModelScope.launch {
            dataStoreManager.storeValue(stringPreferencesKey(IS_USER_LOGGED_IN), false.toString())
        }
    }
    fun checkForLoggedIn() {
        viewModelScope.launch {
            dataStoreManager.readValue(stringPreferencesKey(IS_USER_LOGGED_IN)) {
                    _isLoggedIn.postValue(this.toBoolean())


            }
        }
    }
}