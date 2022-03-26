package tj.abad.duobtms.ui.road.loading

import android.view.KeyCharacterMap
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.repository.RoadRepository
import javax.inject.Inject

@HiltViewModel
class RoadLoadingViewModel @Inject constructor(
    private val roadRepository: RoadRepository
) : ViewModel() {
    private var barcodeManager: BarcodeManager? = null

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

    fun getIncomeCargoByBarcode(barcode: String): IncomeCargo? {
        return roadRepository.getCargoInformationByBarcode(barcode)
    }

    fun loadCargoIntoRoad(barcode: String, roadId: Long) {
        roadRepository.loadCargoIntoRoadOrWarehouse(roadId = roadId, cargoBarcode = barcode) {}
    }

    fun loadRoad(roadId: Long) {
        roadRepository.loadRoad(roadId)
    }

}