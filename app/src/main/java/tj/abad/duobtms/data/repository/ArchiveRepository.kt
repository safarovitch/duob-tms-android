package tj.abad.duobtms.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager

open class ArchiveRepository(
    private val db: AppDatabase,
    private val dataStoreManager: DataStoreManager
) {

    fun deleteArchivedData() {
        runBlocking(Dispatchers.IO) {
            db.applicationDao().deleteArchived()
            db.cargoDao().deleteArchived()
            db.incomeCargoWithCargosDao().deleteArchived()
            db.roadDao().deleteArchived()
        }
    }
}