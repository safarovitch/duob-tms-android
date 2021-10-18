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
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.core.view.WindowCompat
import androidx.work.*
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import tj.abad.duobtms.device.DeviceModel
import tj.abad.duobtms.device.DeviceReceiver
import tj.abad.duobtms.ui.MainContainer
import tj.abad.duobtms.work.workers.SyncConstantsWorker
import tj.abad.duobtms.work.workers.SyncIncomeFromServerToLocalWorker
import tj.abad.duobtms.work.workers.SyncRoadWorker
import java.util.concurrent.TimeUnit


@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    private val baseViewModel: BaseViewModel by viewModels()
    private lateinit var bluetoothAdapter: BluetoothAdapter
    private var btReciever: DeviceReceiver? = null
    private var btList: ArrayList<DeviceModel> = arrayListOf()

    @ExperimentalMaterialApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val constraints =
            Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        baseViewModel.warehouseId.observe(this) {
            it.let {
                if (it != 0L) {
                    val fromServerToLocalRequest =
                        PeriodicWorkRequestBuilder<SyncIncomeFromServerToLocalWorker>(
                            15,
                            TimeUnit.MINUTES
                        ).setConstraints(constraints).build()
                    WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                        "fromServerToLocal",
                        ExistingPeriodicWorkPolicy.KEEP,
                        fromServerToLocalRequest
                    )
                }
            }
        }
        setContent {
            MainContainer(
                viewModel = baseViewModel,
                baseViewModel.btList.observeAsState().value!!,
                setBluetooth = { setBluetooth() })

            val constraintWorkRequest = PeriodicWorkRequestBuilder<SyncConstantsWorker>(
                15,
                TimeUnit.MINUTES
            ).setConstraints(constraints).build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "constants",
                ExistingPeriodicWorkPolicy.KEEP,
                constraintWorkRequest
            )

            val roadRequest =
                PeriodicWorkRequestBuilder<SyncRoadWorker>(15, TimeUnit.MINUTES).setConstraints(
                    constraints
                ).build()
            WorkManager.getInstance(this)
                .enqueueUniquePeriodicWork("road", ExistingPeriodicWorkPolicy.KEEP, roadRequest)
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