package tj.abad.duobtms.ui.road.income

import android.view.KeyCharacterMap
import androidx.lifecycle.*
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.repository.RoadRepository
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class IncomeFromRoadViewModel @Inject constructor(
    private val roadRepository: RoadRepository,
    val dataStoreManager: DataStoreManager
) : ViewModel() {
    private var barcodeManager: BarcodeManager? = null
    private val roadCargos = MutableLiveData<List<IncomeCargo>>(listOf())

    private val _cargoListCount = MutableLiveData(0)
    val cargoListCount: LiveData<Int>
        get() = _cargoListCount

    private val _cargoListWeight = MutableLiveData(0.0)
    val cargoListWeight: LiveData<Double>
        get() = _cargoListWeight

    private val _cargoListVolume = MutableLiveData(0.0)
    val cargoListVolume: LiveData<Double>
        get() = _cargoListVolume


    val isLoadingSuccess = MutableLiveData(false)
    val isRoadHasNotIncomeCargo = MutableLiveData(false)

    init {
        if (KeyCharacterMap.deviceHasKey(BarcodeManager.KEYCODE_BARCODE)) {
            barcodeManager = BarcodeManager()
        }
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

    fun getAllRoadCargos(roadId: Long) = viewModelScope.launch{
        val a = if (roadCargos.value!!.isEmpty()) roadRepository.getAllCargosByRoadId(roadId) else roadCargos.value!!
        roadCargos.postValue(a)
//        var weight = 0.0
//        var volume = 0.0
//        a.forEach { c ->
//            weight += c.totalWeight
//            volume += c.totalVolume
//        }
//        _cargoListCount.postValue(a.size)
//        _cargoListWeight.postValue(weight.toBigDecimal().setScale(2, BigDecimal.ROUND_HALF_EVEN).toDouble())
//        _cargoListVolume.postValue(volume.toBigDecimal().setScale(3, BigDecimal.ROUND_HALF_EVEN).toDouble())
    }

    fun loadCargoIntoWarehouse(barcode: String, onError: (message: String) -> Unit) = viewModelScope.launch {
        val list = roadCargos.value!!.toMutableList()
        if (list.find { v -> v.cargoDtos[0].barcode == barcode } == null) {
            isRoadHasNotIncomeCargo.postValue(true)
            return@launch
        }
        val warehouseId = dataStoreManager.warehouseId.first()
        val ic = getIncomeCargoFromRoadByBarcode(list.toList(), barcode)
        if (ic != null) {
            roadRepository.loadCargoIntoRoadOrWarehouse(warehouseId = warehouseId, cargoBarcode = barcode, onError = onError) {
//                var weight = cargoListWeight.value!!
//                var volume = cargoListVolume.value!!
//                if (list.find { v -> v.id == ic.id } == null) {
//                    weight-=ic.totalWeight
//                    volume-=ic.totalVolume
//                }
//                val count = cargoListCount.value!! - 1
//                _cargoListCount.postValue(count)
//                _cargoListWeight.postValue(weight.toBigDecimal().setScale(2, BigDecimal.ROUND_HALF_EVEN).toDouble())
//                _cargoListVolume.postValue(volume.toBigDecimal().setScale(3, BigDecimal.ROUND_HALF_EVEN).toDouble())
                list.remove(ic)
                roadCargos.postValue(list)
                isLoadingSuccess.postValue(true)
            }
        }

    }

    private fun getIncomeCargoFromRoadByBarcode(cargos: List<IncomeCargo>, barcode: String): IncomeCargo? {
        var ic: IncomeCargo? = null
        cargos.forEach { v ->
            v.cargoDtos.forEach { c ->
                if (c.barcode == barcode) {
                    ic = v
                }
            }
        }
        return ic
    }
}