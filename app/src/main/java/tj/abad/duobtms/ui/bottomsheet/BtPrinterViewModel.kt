package tj.abad.duobtms.ui.bottomsheet

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import net.posprinter.posprinterface.TaskCallback
import net.posprinter.utils.DataForSendToPrinterTSC
import timber.log.Timber
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.device.PrinterBtBinder
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

@HiltViewModel
class BtPrinterViewModel @Inject constructor(val binder: PrinterBtBinder) : ViewModel() {

    fun connectBluetooth(context: Context, address: String, onConnected: () -> Unit) {
        binder.myBinder.ConnectBtPort(address, object : TaskCallback {
            override fun OnSucceed() {
                Toast.makeText(context, "Успешное соединение!", Toast.LENGTH_SHORT).show()
                binder.isConnected = true
                onConnected()
            }

            override fun OnFailed() {
                Toast.makeText(context, "Ошибка соединения!", Toast.LENGTH_SHORT).show()
                binder.isConnected = false
            }

        })

    }

    fun printBarcode(
        count: Int = 1,
        context: Context,
        cargo: Cargo,
        client: String,
        length: Double,
        width: Double,
        height: Double,
        weight: Double,
        cargoType: String
    ) {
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
                    binder.isConnected = false
                }
            }
        ) {
            val volume = BigDecimal.valueOf(width*height*length).setScale(3,RoundingMode.HALF_EVEN)
            val list: MutableList<ByteArray> = mutableListOf()
            list.add(DataForSendToPrinterTSC.sizeBymm(80.0, 60.0))
            list.add(DataForSendToPrinterTSC.gapBymm(1.0, 0.0))
            list.add(DataForSendToPrinterTSC.cls())
            list.add(DataForSendToPrinterTSC.direction(1))
            list.add(DataForSendToPrinterTSC.barCode(30, 427, "128", 120, 0, 270, 3, 7, cargo.barcode))
            list.add(DataForSendToPrinterTSC.text(155, 427, "2", 270, 1, 2, cargo.barcode))
            list.add(DataForSendToPrinterTSC.barCode(605, 55, "128", 120, 0, 90, 3, 7, cargo.barcode))
            list.add(DataForSendToPrinterTSC.text(480, 55, "2", 90, 1, 2, cargo.barcode))
            list.add(DataForSendToPrinterTSC.box(180, 55, 455, 425, 3))
            list.add(DataForSendToPrinterTSC.bar(190, 180, 255, 12))
            list.add(
                DataForSendToPrinterTSC.text(
                    235,
                    70,
                    "5",
                    0,
                    1,
                    2,
                    client
                )
            )
            list.add(
                DataForSendToPrinterTSC.text(
                    200,
                    210,
                    "TSS24.BF2",
                    0,
                    0,
                    0,
                    cargoType
                )
            )
            list.add(
                DataForSendToPrinterTSC.text(
                    200,
                    260,
                    "3",
                    0,
                    0,
                    0,
                    "$volume m3"
                )
            )
            list.add(
                DataForSendToPrinterTSC.text(
                    200,
                    300,
                    "3",
                    0,
                    0,
                    0,
                    "$length/$width/$height m"
                )
            )

            list.add(
                DataForSendToPrinterTSC.text(
                    200,
                    340,
                    "3",
                    0,
                    0,
                    0,
                    "$weight kg"
                )
            )

            list.add(
                DataForSendToPrinterTSC.text(
                    200,
                    380,
                    "3",
                    0,
                    0,
                    0,
                    cargo.createdDate
                )
            )
            list.add(DataForSendToPrinterTSC.print(count))
//            list.add(DataForSendToPrinterTSC.sound(5, 400))
            list
        }
    }

}