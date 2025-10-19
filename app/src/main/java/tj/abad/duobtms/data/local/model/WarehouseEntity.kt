package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.remote.model.Warehouse
import java.util.*

@Immutable
@Entity(
    tableName = WarehouseEntity.TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["deleted"])
    ]
)
data class WarehouseEntity(
    @PrimaryKey
    val id: Long? = null,
    val deleted: Boolean,
    val name: String,
    val destination: Boolean
) {
    companion object {
        const val TABLE_NAME = "warehouses"
    }

    fun toDto(): Warehouse {
        return Warehouse(id, deleted, name, destination)
    }

}