package tj.abad.duobtms.ui.income.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import timber.log.Timber
import tj.abad.duobtms.data.remote.model.Warehouse
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.device.PrinterBtBinder
import javax.inject.Inject

@HiltViewModel
class IncomeListViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository,
    private val barcodeManager: BarcodeManager,
//    private val binder: PrinterBtBinder
) : ViewModel() {

    init {
//        getAllWarehouses()
    }

    private val _warehouseList = MutableLiveData<List<Warehouse>>()
    val warehouseList: LiveData<List<Warehouse>> = _warehouseList

    fun getAllWarehouses() {
        incomeRepository.getWarehouseList()
            .onEach {
                _warehouseList.postValue(it.content)
                Timber.d("88888888888888888888888888888888888888888888888888888888")
                Timber.d(it.toString())

            }
            .flowOn(Dispatchers.IO)
            .catch { e ->
                e.printStackTrace()
                Timber.d("RRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRR")
            }
            .launchIn(viewModelScope)
    }

    fun getAllWarehousesFromDb() {
        incomeRepository.getWarehouseListFromDB()
            .onEach { _warehouseList.postValue(it) }
            .flowOn(Dispatchers.IO)
            .catch { e -> e.printStackTrace() }
            .launchIn(viewModelScope)
    }

    fun addScanListener(listener: ReadListener) {
        barcodeManager.addReadListener(listener)
    }
    fun removeScanListener(listener: ReadListener) {
        barcodeManager.removeReadListener(listener)
    }

    fun printBinder() {
//        Timber.d(binder.myBinder?.btAvailableDevice.toString())
    }

    private val _isLoggedIn = MutableLiveData<Boolean>()
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn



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