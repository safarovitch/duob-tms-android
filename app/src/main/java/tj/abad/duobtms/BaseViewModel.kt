package tj.abad.duobtms

import android.content.Context
import androidx.lifecycle.*
import androidx.work.*
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.asFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import tj.abad.duobtms.data.local.model.SyncState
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
    
    private val _syncState = MutableStateFlow<SyncState>(SyncState.IDLE)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()
    
    // Expose as LiveData for compatibility
    val syncStateLiveData: LiveData<SyncState> = _syncState.asLiveData()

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
        Timber.d("BaseViewModel: Starting sync")
        _syncState.value = SyncState.SYNCING
        
        val constraints =
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        
        // First, sync pending local data TO server
        val pendingApplicationsRequest = OneTimeWorkRequestBuilder<SyncPendingApplicationsToServerWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .addTag("sync_chain")
            .build()
        
        val pendingCargosRequest = OneTimeWorkRequestBuilder<SyncPendingCargosToServerWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .addTag("sync_chain")
            .build()
        
        val pendingIncomeCargosRequest = OneTimeWorkRequestBuilder<SyncPendingIncomeCargosToServerWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .addTag("sync_chain")
            .build()
        
        // Then, sync FROM server TO local
        val applicationRequest =
            OneTimeWorkRequestBuilder<ApplicationSyncFromServerWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .addTag("sync_chain")
                .build()
        val constraintWorkRequest = OneTimeWorkRequestBuilder<SyncConstantsWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .addTag("sync_chain")
            .build()
        val fromServerToLocalRequest =
            OneTimeWorkRequestBuilder<SyncIncomeCargoFromServerToLocalWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .addTag("sync_chain")
                .build()
        val cargoFromServerToLocalRequest =
            OneTimeWorkRequestBuilder<SyncCargoFromServerToLocalWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .addTag("sync_chain")
                .build()
        
        // Chain: sync pending local data first, then sync from server
        // Add unique tag to the last work request for tracking
        val uniqueSyncTag = "sync_${System.currentTimeMillis()}"
        val finalRequest = OneTimeWorkRequestBuilder<SyncRoadFromServerWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .addTag("sync_chain")
            .addTag(uniqueSyncTag)
            .build()
        
        val workContinuation = WorkManager.getInstance(cnt)
            .beginWith(pendingApplicationsRequest)
            .then(pendingCargosRequest)
            .then(pendingIncomeCargosRequest)
            .then(fromServerToLocalRequest)
            .then(cargoFromServerToLocalRequest)
            .then(constraintWorkRequest)
            .then(applicationRequest)
            .then(finalRequest)
        
        workContinuation.enqueue()
        Timber.d("BaseViewModel: Sync work chain enqueued with tag: $uniqueSyncTag")
        
        // Monitor the final work request status
        // Use LiveData and convert to Flow for proper lifecycle management
        viewModelScope.launch {
            val workInfoLiveData = WorkManager.getInstance(cnt)
                .getWorkInfosByTagLiveData(uniqueSyncTag)
            
            // Convert LiveData to Flow and observe
            workInfoLiveData.asFlow().collect { workInfos ->
                val workInfo = workInfos.firstOrNull()
                if (workInfo != null) {
                    Timber.d("BaseViewModel: Work state changed: ${workInfo.state}, id: ${workInfo.id}")
                    when (workInfo.state) {
                        WorkInfo.State.ENQUEUED, WorkInfo.State.RUNNING -> {
                            if (_syncState.value != SyncState.SYNCING) {
                                _syncState.value = SyncState.SYNCING
                                Timber.d("BaseViewModel: Sync in progress")
                            }
                        }
                        WorkInfo.State.FAILED -> {
                            _syncState.value = SyncState.FAILED
                            Timber.e("BaseViewModel: Sync failed - ${workInfo.outputData}")
                            // Reset to IDLE after 5 seconds
                            kotlinx.coroutines.delay(5000)
                            if (_syncState.value == SyncState.FAILED) {
                                _syncState.value = SyncState.IDLE
                            }
                        }
                        WorkInfo.State.SUCCEEDED -> {
                            _syncState.value = SyncState.SUCCESS
                            Timber.d("BaseViewModel: Sync completed successfully")
                            // Reset to IDLE after 3 seconds
                            kotlinx.coroutines.delay(3000)
                            if (_syncState.value == SyncState.SUCCESS) {
                                _syncState.value = SyncState.IDLE
                            }
                        }
                        WorkInfo.State.CANCELLED -> {
                            _syncState.value = SyncState.FAILED
                            Timber.w("BaseViewModel: Sync cancelled")
                        }
                        else -> {
                            // BLOCKED state - keep as SYNCING
                        }
                    }
                }
            }
        }
    }
}