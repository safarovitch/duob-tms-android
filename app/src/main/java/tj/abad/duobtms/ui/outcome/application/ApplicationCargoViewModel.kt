package tj.abad.duobtms.ui.outcome.application

import android.view.KeyCharacterMap
import androidx.lifecycle.ViewModel
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.repository.ApplicationRepository
import javax.inject.Inject

@HiltViewModel
class ApplicationCargoViewModel @Inject constructor(
    private val applicationRepository: ApplicationRepository
): ViewModel() {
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

    fun getIncomeCargoByBarcode(barcode: String): IncomeCargo? {
        return applicationRepository.getCargoInformationByBarcode(barcode)
    }

    fun loadCargosIntoApplication(cargos: List<String>, clientId: Long, amount: Double) {
        applicationRepository.createApplication(cargos, clientId, amount)
    }

//    fun getAllApplicationCargos(roadId: Long): List<IncomeCargo> {
//        return roadRepository.getAllCargosByRoadId(roadId)
//    }
}