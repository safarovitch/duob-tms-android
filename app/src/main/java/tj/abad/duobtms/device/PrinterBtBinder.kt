package tj.abad.duobtms.device

import android.content.*
import android.content.Context.BIND_AUTO_CREATE
import android.os.IBinder
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import net.posprinter.posprinterface.IMyBinder
import net.posprinter.service.PosprinterService
//import net.posprinter.posprinterface.IMyBinder
//import net.posprinter.service.PosprinterService
import timber.log.Timber
import javax.inject.Inject

class PrinterBtBinder @Inject constructor(@ApplicationContext private val context: Context) {
    lateinit var myBinder: IMyBinder
    var isConnected: Boolean = false

    private var mSerconnection: ServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            myBinder = service as IMyBinder
            Timber.d("myBinder  connect")
        }

        override fun onServiceDisconnected(name: ComponentName) {
            Timber.d("myBinder  disconnect")
        }
    }

    init {

        //bind service，get imyBinder
        val intent = Intent(context, PosprinterService::class.java)
        ContextWrapper(context).bindService(intent, mSerconnection, BIND_AUTO_CREATE)
//        bindService(intent, mSerconnection, BIND_AUTO_CREATE)
    }
}