package tj.abad.duobtms.ui.outcome.application

import android.view.KeyCharacterMap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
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
    val cargoStorages = MutableLiveData<List<CargoStorage>>()
    val client = MutableLiveData<Client>()
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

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

    fun getClientById(clientId: Long) = viewModelScope.launch {
        client.postValue(applicationRepository.getClientById(clientId))
    }

    suspend fun getIncomeCargoByBarcode(barcode: String): IncomeCargo? {
        val cargo = applicationRepository.getCargoByBarcode(barcode)
        return applicationRepository.getCargoInformationByBarcode(barcode, if(cargo != null) listOf(cargo) else null)
    }

    fun loadCargosIntoApplication(
        cargos: List<String>,
        clientId: Long,
        amount: Double,
        numberVehicle: String
    ) = viewModelScope.launch {
        applicationRepository.createApplication(cargos, clientId, amount, numberVehicle)
    }

    fun createDraftApplicationWithCargos(
        cargos: List<String>,
        clientId: Long,
        amount: Double,
        numberVehicle: String?
    ) = viewModelScope.launch {
        applicationRepository.createDraftApplication(cargos, clientId, amount, numberVehicle)
    }

    suspend fun getApplicationById(applicationId: String?): Application? {
        return if (applicationId != null) applicationRepository.getApplicationById(applicationId) else null
    }

    suspend fun getApplicationByClientId(clientId: Long): Application? {
        return applicationRepository.getApplicationByClientId(clientId)
    }

    suspend fun getAllApplicationCargos(applicationId: String): List<IncomeCargo> {
        _isLoading.postValue(true)
        val result = applicationRepository.getApplicationCargos(applicationId)
        _isLoading.postValue(false)
        return result
    }

    fun getAllCargoStorages() = viewModelScope.launch {
        cargoStorages.postValue(applicationRepository.getAllCargoStorages())
    }

    fun changeApplicationStatus(applicationId: String, onSuccess: () -> Unit) = viewModelScope.launch {
        applicationRepository.changeApplicationStatus(applicationId, onSuccess)
    }

    fun sendDraftApplication(
        applicationId: String,
        cargoIds: List<String>,
        amount: Double,
        numberVehicle: String,
        onSuccess: () -> Unit
    ) = viewModelScope.launch{
        applicationRepository.sendDraftApplication(applicationId, cargoIds, amount, numberVehicle, onSuccess)
    }

    fun changeDraftApplication(
        applicationId: String,
        cargoIds: List<String>,
        amount: Double,
        numberVehicle: String?,
        onSuccess: () -> Unit
    ) = viewModelScope.launch {
        applicationRepository.changeDraftApplication(applicationId, cargoIds, amount, numberVehicle, onSuccess)
    }
}