package tj.abad.duobtms.ui.income.list

import android.view.KeyCharacterMap
import androidx.lifecycle.ViewModel
import com.android.decode.BarcodeManager
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import tj.abad.duobtms.data.repository.IncomeRepository
import tj.abad.duobtms.device.PrinterBtBinder
import javax.inject.Inject

@HiltViewModel
class IncomeListViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository
) : ViewModel() {
    var barcodeManager: BarcodeManager? = null

    init {
        initScan()
    }

    private fun initScan() {
        if (KeyCharacterMap.deviceHasKey(BarcodeManager.KEYCODE_BARCODE)) {
            barcodeManager = BarcodeManager()
        }
    }

    fun addScanListener(listener: ReadListener) {
        barcodeManager?.addReadListener(listener)
    }

    fun removeScanListener(listener: ReadListener) {
        barcodeManager?.removeReadListener(listener)
    }
}