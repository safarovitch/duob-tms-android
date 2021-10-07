package tj.abad.duobtms

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import timber.log.Timber
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_USER_LOGGED_IN
import tj.abad.duobtms.device.DeviceModel
import tj.abad.duobtms.domain.model.User
import tj.abad.duobtms.work.workers.SyncConstantsWorker
import tj.abad.duobtms.work.workers.SyncIncomeFromServerToLocalWorker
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

    fun syncApp(cnt: Context) {
        val constraints =
            Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val constraintWorkRequest =
            OneTimeWorkRequestBuilder<SyncConstantsWorker>().setConstraints(constraints).build()
        WorkManager.getInstance(cnt).enqueue(constraintWorkRequest)

        val fromServerToLocalRequest =
            OneTimeWorkRequestBuilder<SyncIncomeFromServerToLocalWorker>().setConstraints(
                constraints
            ).build()
        WorkManager.getInstance(cnt).enqueue(fromServerToLocalRequest)
    }
}