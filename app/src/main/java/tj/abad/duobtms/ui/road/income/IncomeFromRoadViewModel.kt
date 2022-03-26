package tj.abad.duobtms.ui.road.income

import android.view.KeyCharacterMap
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.repository.RoadRepository
import javax.inject.Inject

@HiltViewModel
class IncomeFromRoadViewModel @Inject constructor(
    private val roadRepository: RoadRepository,
    val dataStoreManager: DataStoreManager
) : ViewModel() {
    private var barcodeManager: BarcodeManager? = null
    private val warehouseId = dataStoreManager.warehouseId.asLiveData()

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

    fun getAllRoadCargos(roadId: Long): List<IncomeCargo> {
        return roadRepository.getAllCargosByRoadId(roadId)
    }

    fun loadCargoIntoWarehouse(barcode: String, onError: (message: String) -> Unit) {
        val warehouseId = runBlocking { dataStoreManager.warehouseId.first() }
        roadRepository.loadCargoIntoRoadOrWarehouse(warehouseId = warehouseId, cargoBarcode = barcode, onError = onError)
    }
}