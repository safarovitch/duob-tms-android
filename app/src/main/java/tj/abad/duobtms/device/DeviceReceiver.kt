package tj.abad.duobtms.device

import android.widget.ArrayAdapter
import android.content.Intent
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.widget.ListView
import androidx.compose.runtime.MutableState
import androidx.lifecycle.Lifecycle
import tj.abad.duobtms.R
import java.lang.Exception
import java.util.ArrayList

/**
 * Created by charlie on 2017/4/2.
 * Bluetooth search state braodcastrecever
 * 蓝牙搜索广播监听
 */
class DeviceReceiver(
    deviceList: ArrayList<DeviceModel>
) : BroadcastReceiver() {
    private var deviceList_found = ArrayList<DeviceModel>()
//    private val adapter: ArrayAdapter<String>
//    private val listView: ListView
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (BluetoothDevice.ACTION_FOUND == action) {
            //搜索到的新设备
            val btd = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
            //搜索没有配对过的蓝牙设备
            if (btd!!.bondState != BluetoothDevice.BOND_BONDED) {
                if (!deviceList_found.contains(DeviceModel(btd.name, btd.address))) {
                    deviceList_found.add(DeviceModel(btd.name, btd.address))

//                    try {
//                        adapter.notifyDataSetChanged()
////                        listView.notify()
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
                }
            }
        } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED == action) {
            //搜索结束
//            if (deviceList_found.size == 0) {
//                deviceList_found.add(context.getString(R.string.none_ble_device))
////                try {
////                    adapter.notifyDataSetChanged()
////                } catch (e: Exception) {
////                    e.printStackTrace()
////                }
//            }
        }
    }

    init {
        this.deviceList_found = deviceList
    }
}