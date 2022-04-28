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

    fun getIncomeCargoByBarcode(barcode: String, roadId: Long, onError: (msg: String) -> Unit) =
        viewModelScope.launch {
            val ic = roadRepository.getCargoInformationByBarcode(barcode)
            if (ic?.cargoDtos?.get(0)?.roadId == roadId) {
                isRoadHasIncomeCargo.postValue(true)
                return@launch
            }
            if (ic != null) {
                loadCargoIntoRoad(barcode, roadId, onError) {
                    isLoadingSuccess.postValue(true)
                    isEmptyIncomeCargo.postValue(false)
                }
            } else {
                isEmptyIncomeCargo.postValue(true)
            }
        }

    fun loadCargoIntoRoad(
        barcode: String,
        roadId: Long,
        onError: (msg: String) -> Unit,
        onSuccess: () -> Unit
    ) = viewModelScope.launch {
        roadRepository.loadCargoIntoRoadOrWarehouse(
            roadId = roadId,
            cargoBarcode = barcode,
            onError = onError,
            onSuccess = onSuccess
        )
    }

    fun loadRoad(roadId: Long, onError: (msg: String) -> Unit, onSuccess: () -> Unit) =
        viewModelScope.launch {
            val list = roadRepository.getAllCargosByRoadId(roadId)
            if (list.isEmpty()) {
                onError("Рейс пустой!")
                return@launch
            } else {
                roadRepository.loadRoad(roadId, onSuccess)
            }
        }

}