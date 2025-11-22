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
    val loadedCargos = MutableLiveData<List<IncomeCargo>>(listOf())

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
            try {
                val ic = roadRepository.getCargoInformationByBarcode(barcode)
                if (ic != null && ic.cargoDtos.isNotEmpty()) {
                    // Check if cargo is already in this road
                    if (ic.cargoDtos[0].roadId == roadId) {
                        isRoadHasIncomeCargo.postValue(true)
                        return@launch
                    }
                    // Load cargo into road
                    loadCargoIntoRoad(barcode, roadId, onError) {
                        isLoadingSuccess.postValue(true)
                        isEmptyIncomeCargo.postValue(false)
                        // Refresh the list of loaded cargos
                        refreshLoadedCargos(roadId)
                    }
                } else {
                    isEmptyIncomeCargo.postValue(true)
                }
            } catch (e: Exception) {
                android.util.Log.e("RoadLoadingViewModel", "Error scanning barcode: $barcode", e)
                onError("Ошибка при сканировании: ${e.message ?: "Неизвестная ошибка"}")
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

    fun refreshLoadedCargos(roadId: Long) = viewModelScope.launch {
        // Invalidate cache and reload
        roadRepository.invalidateCargosCache(roadId)
        val cargos = roadRepository.getAllCargosByRoadId(roadId)
        loadedCargos.postValue(cargos)
    }

}