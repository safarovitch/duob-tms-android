package tj.abad.duobtms.data.local.db

import androidx.room.TypeConverter
import tj.abad.duobtms.data.local.model.SyncStatus

class SyncStatusTypeConverter {
    
    @TypeConverter
    fun fromSyncStatus(value: SyncStatus?): String? {
        return value?.name
    }
    
    @TypeConverter
    fun toSyncStatus(value: String?): SyncStatus? {
        return if (value == null) null else try {
            SyncStatus.valueOf(value)
        } catch (e: IllegalArgumentException) {
            SyncStatus.NOT_SYNCED
        }
    }
}

