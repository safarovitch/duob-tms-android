package tj.abad.duobtms

import android.annotation.SuppressLint
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_USER_LOGGED_IN
import tj.abad.duobtms.data.remote.model.Warehouse
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.device.DeviceModel
import tj.abad.duobtms.domain.model.User
import tj.abad.duobtms.work.workers.ConstantsWorker
import javax.inject.Inject

@HiltViewModel
open class BaseViewModel @Inject constructor(
    val dataStoreManager: DataStoreManager
) : ViewModel() {
    val _isLoggedIn = MutableLiveData<Boolean>()
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn
    val _userData = MutableLiveData<User>()
    val userData: LiveData<User> = _userData

    val _btList = MutableLiveData<List<DeviceModel>>(arrayListOf())
    val btList: LiveData<List<DeviceModel>> = _btList

    //TODO вывести isLoggedIn в отдельный ViewModel и injected по необходимости в скрины
    //TODO перейти из LiveData в State
    init {
//        runBlocking(Dispatchers.IO) {
//            _isLoggedIn.postValue(dataStoreManager.isUserLoggedIn.first())
//        }
        viewModelScope.launch {
//            _isLoggedIn.postValue(dataStoreManager.isUserLoggedIn.first())
            dataStoreManager.readValue(booleanPreferencesKey(IS_USER_LOGGED_IN)) {
                    _isLoggedIn.postValue(this)
                    Timber.d("THAT$this")
            }
        }
    }

    fun logOutUser() {
        viewModelScope.launch {
            dataStoreManager.storeValue(
                booleanPreferencesKey(IS_USER_LOGGED_IN),
                false
            )
        }
    }





}