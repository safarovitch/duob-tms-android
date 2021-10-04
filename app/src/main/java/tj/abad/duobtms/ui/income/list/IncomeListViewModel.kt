package tj.abad.duobtms.ui.income.list

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber
import tj.abad.duobtms.BaseViewModel
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.model.Warehouse
import tj.abad.duobtms.data.repository.IncomeRepository
import javax.inject.Inject

@HiltViewModel
class IncomeListViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository,
    dataStoreManager: DataStoreManager,
//    syncRepository: SyncRepository
) : BaseViewModel(dataStoreManager) {

//    init {
//        getAllWarehousesFromDb()
//    }

    private val _warehouseList = MutableLiveData<List<Warehouse>>()
    val warehouseList: LiveData<List<Warehouse>> = _warehouseList

//    fun getAllWarehouses() {
//        incomeRepository.getWarehouseList()
//            .onEach {
//                _warehouseList.postValue(it.content)
//                Timber.d("88888888888888888888888888888888888888888888888888888888")
//                Timber.d(it.toString())
//
//            }
//            .flowOn(Dispatchers.IO)
//            .catch { e ->
//                e.printStackTrace()
//                Timber.d("RRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRR")
//            }
//            .launchIn(viewModelScope)
//    }

//    fun getAllWarehousesFromDb() {
//       val clients = incomeRepository.getClientList()
//        print(clients)
//            .onEach { _warehouseList.postValue(it) }
//            .flowOn(Dispatchers.IO)
//            .catch { e -> e.printStackTrace() }
//            .launchIn(viewModelScope)
//    }

//    private val _isLoggedIn = MutableLiveData<Boolean>()
//    val isLoggedIn: LiveData<Boolean> = _isLoggedIn



//    fun checkForLoggedIn() {
//        viewModelScope.launch {
//            dataStoreManager.readValue(booleanPreferencesKey(DataStoreManager.IS_USER_LOGGED_IN)) {
//                _isLoggedIn.postValue(this)
//
//
//            }
//        }
//    }
}