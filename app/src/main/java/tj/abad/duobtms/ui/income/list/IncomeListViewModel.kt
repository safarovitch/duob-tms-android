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
import net.posprinter.posprinterface.TaskCallback
import timber.log.Timber
import tj.abad.duobtms.data.remote.model.Warehouse
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.device.PrinterBtBinder
import javax.inject.Inject

@HiltViewModel
class IncomeListViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository,
    private val barcodeManager: BarcodeManager,
    private val binder: PrinterBtBinder
) : ViewModel() {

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

    fun addScanListener(listener: ReadListener) {
        barcodeManager.addReadListener(listener)
    }
    fun removeScanListener(listener: ReadListener) {
        barcodeManager.removeReadListener(listener)
    }

    fun printBinder() {
//        binder.myBinder.ConnectBtPort("2D", object: TaskCallback {
//            override fun OnSucceed() {
//                TODO("Not yet implemented")
//            }
//
//            override fun OnFailed() {
//                TODO("Not yet implemented")
//            }
//
//        })

    }
}