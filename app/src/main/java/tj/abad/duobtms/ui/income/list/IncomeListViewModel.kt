package tj.abad.duobtms.ui.income.list

import android.view.KeyCharacterMap
import androidx.lifecycle.*
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.internal.operators.single.SingleDoOnSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_LOADING
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.CargoDimensionsModel
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.data.repository.RoadRepository
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class IncomeListViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository,
    private val roadRepository: RoadRepository,
    val dataStoreManager: DataStoreManager
) : ViewModel() {

    private var barcodeManager: BarcodeManager? = null
    var warehouseId: LiveData<Long> = dataStoreManager.warehouseId.asLiveData()
    private val _incomeCargoListCount = MutableLiveData(0)
    val incomeCargoListCount: LiveData<Int>
        get() = _incomeCargoListCount

    private val _incomeCargoListWeight = MutableLiveData(0.0)
    val incomeCargoListWeight: LiveData<Double>
        get() = _incomeCargoListWeight

    private val _incomeCargoListVolume = MutableLiveData(0.0)
    val incomeCargoListVolume: LiveData<Double>
        get() = _incomeCargoListVolume

    val icByBarcode = MutableLiveData<IncomeCargo>()

    init {
        if (KeyCharacterMap.deviceHasKey(BarcodeManager.KEYCODE_BARCODE)) {
            barcodeManager = BarcodeManager()
        }
//        getAllIncomeCargos()
    }

    fun addScanListener(listener: ReadListener) {
        if (barcodeManager != null) {
            barcodeManager!!.addReadListener(listener)
        }
    }

    fun removeScanListener(listener: ReadListener) {
        if (barcodeManager != null) {
            barcodeManager!!.removeReadListener(listener)
        }
    }

    fun getAllIncomeCargos() =
        viewModelScope.launch {
            dataStoreManager.storeValue(IS_LOADING, true)
            val list = incomeRepository.getAllIncomeCargo()
            var weight = 0.0
            var volume = 0.0
            list.forEach { c ->
                weight += c.totalWeight
                volume += c.totalVolume
            }
            _incomeCargoListCount.postValue(list.size)
            _incomeCargoListWeight.postValue(weight.toBigDecimal().setScale(2, BigDecimal.ROUND_HALF_EVEN).toDouble())
            _incomeCargoListVolume.postValue(volume.toBigDecimal().setScale(3, BigDecimal.ROUND_HALF_EVEN).toDouble())
            dataStoreManager.storeValue(IS_LOADING, false)
        }

    suspend fun getIncomeCargoByBarcode(barcode: String): IncomeCargo? {
        return incomeRepository.getCargoInformationByBarcode(barcode)
    }

    suspend fun getCargoByBarcode(barcode: String): Cargo? {
        return incomeRepository.getCargoByBarcode(barcode)
    }

    fun returnCargo(cargo: Cargo, onSuccess: () -> Unit) = viewModelScope.launch {
        incomeRepository.returnCargo(cargo, onSuccess)
    }

    fun loadCargoFromOtherWarehouse(barcode: String, warehouseId: Long,  onSuccess: () -> Unit, onError: (String) -> Unit) = viewModelScope.launch {
        roadRepository.loadCargoIntoRoadOrWarehouse(warehouseId = warehouseId, cargoBarcode = barcode, onError = onError, onSuccess = onSuccess)
    }

    fun editCargo(barcode: String, cargoDimensionsModel: CargoDimensionsModel) = viewModelScope.launch {
        incomeRepository.editCargo(barcode, cargoDimensionsModel)
    }

    fun deleteCargo(cargo: Cargo, onSuccess: () -> Unit) = viewModelScope.launch {
        incomeRepository.deleteCargo(cargo = cargo, onSuccess)
    }

}