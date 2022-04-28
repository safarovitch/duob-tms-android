package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.CargoStorageEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.CargoStorage

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
class CargoStorageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val freeTime: Int,
    val price: Double,
    var archived: Boolean? = false
) {
    companion object {
        const val TABLE_NAME = "cargo_storages"
    }
    fun toDto(): CargoStorage {
        return CargoStorage(id, freeTime, price, archived = archived)
    }
}