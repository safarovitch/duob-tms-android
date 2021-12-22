package tj.abad.duobtms.ui.income.list

import android.view.KeyCharacterMap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.CargoDimensionsModel
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.repository.IncomeRepository
import javax.inject.Inject

@HiltViewModel
class IncomeListViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository,
    dataStoreManager: DataStoreManager
) : ViewModel() {
    private var barcodeManager: BarcodeManager? = null
    var warehouseId: LiveData<Long> = dataStoreManager.warehouseId.asLiveData()
    private val _incomeCargoList = MutableLiveData<List<IncomeCargo>>(listOf())
    val incomeCargoList: LiveData<List<IncomeCargo>>
        get() = _incomeCargoList

    init {
        if (KeyCharacterMap.deviceHasKey(BarcodeManager.KEYCODE_BARCODE)) {
            barcodeManager = BarcodeManager()
        }
        getAllIncomeCargos()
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

    fun getAllIncomeCargos() {
        _incomeCargoList.postValue(incomeRepository.getAllIncomeCargo())
    }

    fun getIncomeCargoByBarcode(barcode: String): IncomeCargo? {
        return incomeRepository.getCargoInformationByBarcode(barcode)
    }

    fun getCargoByBarcode(barcode: String): Cargo? {
        return incomeRepository.getCargoByBarcode(barcode)
    }

    fun returnCargo(cargo: Cargo) {
        incomeRepository.returnCargo(cargo)
    }

    fun editCargo(barcode: String, cargoDimensionsModel: CargoDimensionsModel) {
        incomeRepository.editCargo(barcode, cargoDimensionsModel)
    }

    fun deleteCargo(cargo: Cargo) {
        incomeRepository.deleteCargo(cargo = cargo)
    }

}