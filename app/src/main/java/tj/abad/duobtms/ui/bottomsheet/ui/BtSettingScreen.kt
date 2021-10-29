package tj.abad.duobtms.ui.bottomsheet.ui

import android.widget.Toast
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import tj.abad.duobtms.device.DeviceModel
import tj.abad.duobtms.ui.bottomsheet.BtPrinterViewModel
import tj.abad.duobtms.ui.bottomsheet.ui.controls.SheetControls

@Composable
fun BtSettingScreen(
    btList: List<DeviceModel>,
    btPrinterViewModel: BtPrinterViewModel,
    closeSheet: () -> Unit
) {
    val (device, onSelectDevice) = remember {
        mutableStateOf<DeviceModel?>(null)
    }
    val context = LocalContext.current

    val handleConnect = {
        if (device?.address.isNullOrEmpty()) {
            Toast.makeText(context, "Выберите устройство!", Toast.LENGTH_SHORT).show()
        } else {
            btPrinterViewModel.connectBluetooth(context, device?.address!!) {
                closeSheet()
            }
        }
    }

    Surface {
        BottomSheet(
            topSection = {
                TopSection(btList = btList, onSelectDevice = onSelectDevice)
            },
            playerControls = {
                SheetControls(onConnectBluetooth = handleConnect, closeSheet = closeSheet)
            }
        )
    }
}