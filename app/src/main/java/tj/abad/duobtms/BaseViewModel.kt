package tj.abad.duobtms

import android.content.Context
import androidx.lifecycle.*
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_USER_LOGGED_IN
import tj.abad.duobtms.device.DeviceModel
import tj.abad.duobtms.work.workers.SyncConstantsWorker
import tj.abad.duobtms.work.workers.SyncIncomeFromServerToLocalWorker
import tj.abad.duobtms.work.workers.SyncRoadWorker
import javax.inject.Inject

@HiltViewModel
open class BaseViewModel @Inject constructor(
    val dataStoreManager: DataStoreManager
) : ViewModel() {
    var isLoggedIn: LiveData<Boolean> = dataStoreManager.isUserLoggedIn.asLiveData()
    var warehouseId: LiveData<Long> = dataStoreManager.warehouseId.asLiveData()

    var userName: LiveData<String> = dataStoreManager.userName.asLiveData()
    var userImageUrl: LiveData<String> = dataStoreManager.userImageUrl.asLiveData()

    val _btList = MutableLiveData<List<DeviceModel>>(arrayListOf())
    val btList: LiveData<List<DeviceModel>> = _btList

    fun logOutUser() {
        viewModelScope.launch {
            dataStoreManager.storeValue(
                IS_USER_LOGGED_IN,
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

        val roadRequest =
            OneTimeWorkRequestBuilder<SyncRoadWorker>().setConstraints(constraints).build()
        WorkManager.getInstance(cnt).enqueue(roadRequest)
    }
}