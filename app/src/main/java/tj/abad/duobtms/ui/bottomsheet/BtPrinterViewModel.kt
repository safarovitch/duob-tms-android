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
            val list: MutableList<ByteArray> = mutableListOf()
            list.add(DataForSendToPrinterTSC.sizeBymm(50.0, 60.0))
            list.add(DataForSendToPrinterTSC.gapBymm(2.0, 0.0))
            list.add(DataForSendToPrinterTSC.cls())
            list.add(DataForSendToPrinterTSC.direction(0))
            list.add(DataForSendToPrinterTSC.barCode(10, 15, "128", 128, 1, 0, 2, 2, cargo.barcode))
            list.add(
                DataForSendToPrinterTSC.text(
                    10,
                    180,
                    "TSS24.BF2",
                    0,
                    1,
                    1,
                    "Владелец: $client"
                )
            )
            list.add(
                DataForSendToPrinterTSC.text(
                    10,
                    210,
                    "TSS24.BF2",
                    0,
                    1,
                    1,
                    "Д/Ш/В: $length / $width / $height"
                )
            )

            list.add(
                DataForSendToPrinterTSC.text(
                    10,
                    240,
                    "TSS24.BF2",
                    0,
                    1,
                    1,
                    "Вес: $weight кг"
                )
            )
            list.add(
                DataForSendToPrinterTSC.text(
                    10,
                    270,
                    "TSS24.BF2",
                    0,
                    1,
                    1,
                    "Груз: $cargoType"
                )
            )
            list.add(
                DataForSendToPrinterTSC.text(
                    10,
                    300,
                    "TSS24.BF2",
                    0,
                    1,
                    1,
                    "Дата: ${cargo.createdDate}"
                )
            )
//            list.add(DataForSendToPrinterTSC.text(10,60,"2",0,1,1,"Date:")); //5chars*12dots=60dots
//            list.add(DataForSendToPrinterTSC.text(150,60,"2",0,1,1,"18.10,2021 16:00"));//16chars*12dots=192dots
//            list.add(DataForSendToPrinterTSC.text(10,86,"2",0,1,1,"Title 1:")); //8chars*12dots=96dots
//            list.add(DataForSendToPrinterTSC.text(150,86,"2",0,1,1,"subtitle1"));//9chars*12dots=108dots
//            list.add(DataForSendToPrinterTSC.text(10,112,"2",0,1,1,"Привет")); //8chars*12dots=96dots
//            list.add(DataForSendToPrinterTSC.text(150,112,"2",0,1,1,"subtitle2"));//9chars*12dots=108dots
//            list.add(DataForSendToPrinterTSC.text(10,138,"2",0,1,1,"Title 3:")); //8chars*12dots=96dots
//            list.add(DataForSendToPrinterTSC.text(150,138,"2",0,1,1,"subtitle3"));//9chars*12dots=108dots
//            list.add(DataForSendToPrinterTSC.text(10,164,"2",0,1,1,"Title 4:")); //8chars*12dots=96dots
//            list.add(DataForSendToPrinterTSC.text(150,164,"2",0,1,1,"subtitle4"));//9chars*12dots=108dots
            list.add(DataForSendToPrinterTSC.print(count))
//            list.add(DataForSendToPrinterTSC.sound(5, 400))
            list
        }
    }

}