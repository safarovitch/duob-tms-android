package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.remote.model.Warehouse
import java.util.*

@Immutable
@Entity(tableName = WarehouseEntity.TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class WarehouseEntity(
    @PrimaryKey
    val id: Long? = null,
    val name: String,
    val createdDate: Date?,
    val updatedDate: Date?
) {
    companion object {
        const val TABLE_NAME = "warehouses"
    }

    fun toDto(): Warehouse {
        return Warehouse(id, name, createdDate, updatedDate)
    }

}