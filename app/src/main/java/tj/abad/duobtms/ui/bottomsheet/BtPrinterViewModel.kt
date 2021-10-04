package tj.abad.duobtms.ui.bottomsheet

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.android.decode.ReadListener
import dagger.hilt.android.lifecycle.HiltViewModel
import net.posprinter.posprinterface.ProcessData
import net.posprinter.posprinterface.TaskCallback
import net.posprinter.utils.DataForSendToPrinterTSC
import timber.log.Timber
import tj.abad.duobtms.device.PrinterBtBinder
import java.util.ArrayList
import javax.inject.Inject

@HiltViewModel
class BtPrinterViewModel @Inject constructor(val binder: PrinterBtBinder) : ViewModel() {

    fun connectBluetooth(context: Context, address: String) {
        binder.myBinder.ConnectBtPort(address, object : TaskCallback {
            override fun OnSucceed() {
                Toast.makeText(context, "Успешное соединение!", Toast.LENGTH_LONG).show()
                binder.isConnected = true
                Timber.d("Connected")
            }

            override fun OnFailed() {
                Toast.makeText(context, "Ошибка соединения!", Toast.LENGTH_LONG).show()
                binder.isConnected = false
                Timber.d("FAILED")
            }

        })

    }

    fun printBarcode(context: Context, barcode: String) {
        binder.myBinder.WriteSendData(
            object : TaskCallback {
                override fun OnSucceed() {
            Toast.makeText(
                context,
                "Успешно отправлено",
                Toast.LENGTH_SHORT
            ).show()
                }

                override fun OnFailed() {
            Toast.makeText(
                context,
                "Ошибка отправки",
                Toast.LENGTH_SHORT
            ).show()
                }
            }
        ) {
            Timber.d(barcode)
            val list: MutableList<ByteArray> = mutableListOf()
            list.add(DataForSendToPrinterTSC.sizeBymm(50.0, 30.0))
            list.add(DataForSendToPrinterTSC.gapBymm(2.0, 0.0))
            list.add(DataForSendToPrinterTSC.cls())
            list.add(DataForSendToPrinterTSC.direction(0))
            list.add(DataForSendToPrinterTSC.barCode(10, 15, "128", 100, 1, 0, 2, 2, barcode))
            list.add(DataForSendToPrinterTSC.print(1))
//            list.add(DataForSendToPrinterTSC.sound(5, 400))
            list
        }
    }

}