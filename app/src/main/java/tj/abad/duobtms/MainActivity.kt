package tj.abad.duobtms

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.work.*
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import tj.abad.duobtms.device.DeviceModel
import tj.abad.duobtms.device.DeviceReceiver
import tj.abad.duobtms.ui.MainContainer
import tj.abad.duobtms.work.workers.SyncCargoFromServerToLocalWorker
import tj.abad.duobtms.work.workers.SyncConstantsWorker
import tj.abad.duobtms.work.workers.SyncIncomeCargoFromServerToLocalWorker
import tj.abad.duobtms.work.workers.SyncRoadFromServerWorker
import java.util.concurrent.TimeUnit


@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    private val baseViewModel: BaseViewModel by viewModels()
    private lateinit var bluetoothAdapter: BluetoothAdapter
    private var btReciever: DeviceReceiver? = null
    private var btList: ArrayList<DeviceModel> = arrayListOf()

    @ExperimentalComposeUiApi
    @ExperimentalMaterialApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        baseViewModel._btList.observe(this, {
            val list = arrayListOf<DeviceModel>()
            it.forEach { v ->
                list.add(v)
            }
            btList = list
        })
        setContent {
            MainContainer(viewModel = hiltViewModel(), setBluetooth = { setBluetooth() })
            baseViewModel.syncApp(this)
            baseViewModel.setupDeleteArchivedRows(this)
        }
    }

    var activityResultLauncher = registerForActivityResult(StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            showBluetoothList()
        }
    }

    private fun setBluetooth() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (!bluetoothAdapter.isEnabled) {
            val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            activityResultLauncher.launch(intent)
        } else {
            showBluetoothList()
        }
    }

    private fun showBluetoothList() {
        if (!bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.startDiscovery()
        }
        btReciever = DeviceReceiver(btList)

        val filterStart = IntentFilter(BluetoothDevice.ACTION_FOUND)
        val filterEnd = IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        registerReceiver(btReciever, filterStart)
        registerReceiver(btReciever, filterEnd)
        findAvailableDevice()
    }

    private fun findAvailableDevice() {
        val device = bluetoothAdapter.bondedDevices
        btList.clear()
        Timber.d(device.iterator().next().name)
        Timber.d(device.iterator().next().address)
        val btd = device.iterator().next()
        btList.add(
            DeviceModel(btd.name, btd.address)
        )
        baseViewModel._btList.value = btList
    }


}