package tj.abad.duobtms.app.initializer

import android.content.Context
import androidx.startup.Initializer
import timber.log.Timber
import tj.abad.duobtms.BuildConfig

class TimberInitializer: Initializer<Unit> {
    override fun create(context: Context) {
        if (!BuildConfig.DEBUG) return
        Timber.plant(Timber.DebugTree())
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> = mutableListOf()
}