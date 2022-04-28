package tj.abad.duobtms.ui.road.loading

import android.view.KeyCharacterMap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.repository.RoadRepository
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class RoadLoadingViewModel @Inject constructor(
    private val roadRepository: RoadRepository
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


    val isEmptyIncomeCargo = MutableLiveData(false)
    val isLoadingSuccess = MutableLiveData(false)
    val isRoadHasIncomeCargo = MutableLiveData(false)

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

    fun getAllRoadCargos(roadId: Long) = viewModelScope.launch {
        val a = if (roadCargos.value!!.isEmpty()) roadRepository.getAllCargosByRoadId(roadId) else roadCargos.value!!
        roadCargos.postValue(a)
//        var weight = 0.0
//        var volume = 0.0
//        a.forEach { c ->
//            weight += c.totalWeight
//            volume += c.totalVolume
//        }
        _cargoListCount.postValue(a.size)
//        _cargoListWeight.postValue(weight.toBigDecimal().setScale(2, BigDecimal.ROUND_HALF_EVEN).toDouble())
//        _cargoListVolume.postValue(volume.toBigDecimal().setScale(3, BigDecimal.ROUND_HALF_EVEN).toDouble())
    }

    fun getIncomeCargoByBarcode(barcode: String, roadId: Long, onError: (msg: String) -> Unit) = viewModelScope.launch {
        val ic = roadRepository.getCargoInformationByBarcode(barcode)
        if (roadCargos.value!!.find { v -> v.cargoDtos[0].barcode == barcode } != null) {
            isRoadHasIncomeCargo.postValue(true)
            return@launch
        }
        if (ic != null) {
            loadCargoIntoRoad(barcode, roadId, onError) {
                isLoadingSuccess.postValue(true)
                val list = roadCargos.value!!.toMutableList()
//                var weight = cargoListWeight.value!!
//                var volume = cargoListVolume.value!!
//                if (list.find { v -> v.id == ic.id } == null) {
//                    weight+=ic.totalWeight
//                    volume+=ic.totalVolume
//                }
//                val count = cargoListCount.value!! + 1
//                _cargoListCount.postValue(count)
//                _cargoListWeight.postValue(weight.toBigDecimal().setScale(2, BigDecimal.ROUND_HALF_EVEN).toDouble())
//                _cargoListVolume.postValue(volume.toBigDecimal().setScale(3, BigDecimal.ROUND_HALF_EVEN).toDouble())
                list.add(ic)
                roadCargos.postValue(list)
                isEmptyIncomeCargo.postValue(false)
            }
        } else {
        isEmptyIncomeCargo.postValue(true)
        }
    }

    fun loadCargoIntoRoad(barcode: String, roadId: Long, onError: (msg: String) -> Unit, onSuccess: () -> Unit) = viewModelScope.launch {
        roadRepository.loadCargoIntoRoadOrWarehouse(roadId = roadId, cargoBarcode = barcode, onError = onError, onSuccess = onSuccess)
    }

    fun loadRoad(roadId: Long) = viewModelScope.launch {
        roadRepository.loadRoad(roadId)
    }

}