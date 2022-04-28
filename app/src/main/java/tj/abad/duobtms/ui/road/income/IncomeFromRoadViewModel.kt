package tj.abad.duobtms.ui.road.income

import android.view.KeyCharacterMap
import androidx.lifecycle.*
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.repository.RoadRepository
import javax.inject.Inject

@HiltViewModel
class IncomeFromRoadViewModel @Inject constructor(
    private val roadRepository: RoadRepository,
    val dataStoreManager: DataStoreManager
) : ViewModel() {
    private var barcodeManager: BarcodeManager? = null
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

    fun loadCargoIntoWarehouse(barcode: String, roadId: Long, onError: (message: String) -> Unit) = viewModelScope.launch {
        val cargo = roadRepository.getCargoInformationByBarcode(barcode = barcode)
        val warehouseId = dataStoreManager.warehouseId.first()
        if (cargo != null) {
            if (cargo.cargoDtos[0].roadId != roadId) {
                  isRoadHasNotIncomeCargo.postValue(true)
                return@launch
            }
            roadRepository.loadCargoIntoRoadOrWarehouse(warehouseId = warehouseId, cargoBarcode = barcode, onError = onError) {
                isLoadingSuccess.postValue(true)
            }
        }
    }
}