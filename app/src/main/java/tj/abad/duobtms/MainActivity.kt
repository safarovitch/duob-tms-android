package tj.abad.duobtms

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import tj.abad.duobtms.ui.MainContainer
import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothDevice
import android.content.IntentFilter
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView

import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import timber.log.Timber
import tj.abad.duobtms.device.DeviceReceiver


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var bluetoothAdapter: BluetoothAdapter
    private var btReciever: DeviceReceiver? = null
    private var btList: ArrayList<String> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MainContainer(viewModel = hiltViewModel())
        }
        setBluetooth()
    }

    var activityResultLauncher = registerForActivityResult(StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // There are no request codes
        }
    }

   fun setBluetooth() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (!bluetoothAdapter.isEnabled) {
            val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            activityResultLauncher.launch(intent)
        } else {
            showblueboothlist()
        }
    }

    private fun showblueboothlist() {
        if (!bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.startDiscovery()
        }
        btReciever = DeviceReceiver(btList)

        val filterStart = IntentFilter(BluetoothDevice.ACTION_FOUND)
        val filterEnd = IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        registerReceiver(btReciever, filterStart)
        registerReceiver(btReciever, filterEnd)
//        setDlistener()
        findAvalibleDevice()
    }

    private fun findAvalibleDevice() {
        val device = bluetoothAdapter.bondedDevices
        btList.clear()
        Timber.d(device.toString())
//        if (device.size > 0) {
//            val it: Iterator<BluetoothDevice> = device.iterator()
//            while (it.hasNext()) {
//                val btd = it.next()
//                btList.add(
//                    """
//                    ${btd.name}
//                    ${btd.address}
//                    """.trimIndent()
//                )
//            }
//        } else {
//            btList.add("No can be matched to use bluetooth")
//        }
    }


}