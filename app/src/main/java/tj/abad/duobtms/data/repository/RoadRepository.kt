package tj.abad.duobtms.data.repository

import android.content.Context
import timber.log.Timber
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.RoadApi

open class RoadRepository(
    private val api: RoadApi,
    private val db: AppDatabase,
    private val dataStoreManager: DataStoreManager,
    private val context: Context
) {
    init {
        Timber.d("HERE!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!")
    }
}