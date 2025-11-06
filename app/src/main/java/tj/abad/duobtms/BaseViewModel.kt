package tj.abad.duobtms

import android.content.Context
import androidx.lifecycle.*
import androidx.work.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_LOADING
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_USER_LOGGED_IN
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.USER_ID
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.USER_JWT
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.USER_NAME
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.USER_WAREHOUSE_ID
import tj.abad.duobtms.device.DeviceModel
import tj.abad.duobtms.work.workers.*
import javax.inject.Inject

@HiltViewModel
open class BaseViewModel @Inject constructor(
    val dataStoreManager: DataStoreManager
) : ViewModel() {
    var isLoading: LiveData<Boolean> = dataStoreManager.isLoading.asLiveData()
    var isLoggedIn: LiveData<Boolean> = dataStoreManager.isUserLoggedIn.asLiveData()
    var warehouseId: LiveData<Long> = dataStoreManager.warehouseId.asLiveData()

    var userName: LiveData<String> = dataStoreManager.userName.asLiveData()
    var userImageUrl: LiveData<String> = dataStoreManager.userImageUrl.asLiveData()

    val _btList = MutableLiveData<List<DeviceModel>>(arrayListOf())

    init {
        // Ensure loading state starts as false
        viewModelScope.launch {
            dataStoreManager.storeValue(IS_LOADING, false)
        }
    }

    fun logOutUser() {
        viewModelScope.launch {
            dataStoreManager.storeValue(IS_USER_LOGGED_IN, false)
            dataStoreManager.storeValue(USER_JWT, "")
            dataStoreManager.storeValue(USER_NAME, "")
            dataStoreManager.storeValue(USER_WAREHOUSE_ID, 0L)
            dataStoreManager.storeValue(USER_ID, 0L)
        }
    }

    fun syncApp(cnt: Context) = viewModelScope.launch {
        val constraints =
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        
        // First, sync pending local data TO server
        val pendingApplicationsRequest = OneTimeWorkRequestBuilder<SyncPendingApplicationsToServerWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        
        val pendingCargosRequest = OneTimeWorkRequestBuilder<SyncPendingCargosToServerWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        
        val pendingIncomeCargosRequest = OneTimeWorkRequestBuilder<SyncPendingIncomeCargosToServerWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        
        // Then, sync FROM server TO local
        val applicationRequest =
            OneTimeWorkRequestBuilder<ApplicationSyncFromServerWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
        val constraintWorkRequest = OneTimeWorkRequestBuilder<SyncConstantsWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        val fromServerToLocalRequest =
            OneTimeWorkRequestBuilder<SyncIncomeCargoFromServerToLocalWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
        val cargoFromServerToLocalRequest =
            OneTimeWorkRequestBuilder<SyncCargoFromServerToLocalWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
        val roadRequest =
            OneTimeWorkRequestBuilder<SyncRoadFromServerWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()

        // Chain: sync pending local data first, then sync from server
        WorkManager.getInstance(cnt)
            .beginWith(pendingApplicationsRequest)
            .then(pendingCargosRequest)
            .then(pendingIncomeCargosRequest)
            .then(fromServerToLocalRequest)
            .then(cargoFromServerToLocalRequest)
            .then(constraintWorkRequest)
            .then(applicationRequest)
            .then(roadRequest)
            .enqueue()
    }
}