package tj.abad.duobtms.ui.outcome.application

import android.view.KeyCharacterMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.data.remote.model.CargoStorage
import tj.abad.duobtms.data.remote.model.Client
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.repository.ApplicationRepository
import javax.inject.Inject

@HiltViewModel
class ApplicationCargoViewModel @Inject constructor(
    private val applicationRepository: ApplicationRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {
    private var barcodeManager: BarcodeManager? = null
    val warehouseId = dataStoreManager.warehouseId.asLiveData()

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

    fun getClientById(clientId: Long): Client? {
        return applicationRepository.getClientById(clientId)
    }

    fun getIncomeCargoByBarcode(barcode: String): IncomeCargo? {
        val cargo = applicationRepository.getCargoByBarcode(barcode)
        return applicationRepository.getCargoInformationByBarcode(barcode, if(cargo != null) listOf(cargo) else null)
    }

    fun loadCargosIntoApplication(
        cargos: List<String>,
        clientId: Long,
        amount: Double,
        numberVehicle: String
    ) {
        applicationRepository.createApplication(cargos, clientId, amount, numberVehicle)
    }

    fun createDraftApplicationWithCargos(
        cargos: List<String>,
        clientId: Long,
        amount: Double,
        numberVehicle: String?
    ) {
        applicationRepository.createDraftApplication(cargos, clientId, amount, numberVehicle)
    }

    fun getApplicationById(applicationId: String?): Application? {
        return if (applicationId != null) applicationRepository.getApplicationById(applicationId) else null
    }

    fun getApplicationByClientId(clientId: Long): Application? {
        return applicationRepository.getApplicationByClientId(clientId)
    }

    fun getAllApplicationCargos(applicationId: String): List<IncomeCargo> {
        return applicationRepository.getApplicationCargos(applicationId)
    }

    fun getAllCargoStorages(): List<CargoStorage> {
        return applicationRepository.getAllCargoStorages()
    }

    fun changeApplicationStatus(applicationId: String) {
        applicationRepository.changeApplicationStatus(applicationId)
    }

    fun sendDraftApplication(
        applicationId: String,
        cargoIds: List<String>,
        amount: Double,
        numberVehicle: String
    ) {
        applicationRepository.sendDraftApplication(applicationId, cargoIds, amount, numberVehicle)
    }

    fun changeDraftApplication(
        applicationId: String,
        cargoIds: List<String>,
        amount: Double,
        numberVehicle: String?
    ) {
        applicationRepository.changeDraftApplication(applicationId, cargoIds, amount, numberVehicle)
    }
}