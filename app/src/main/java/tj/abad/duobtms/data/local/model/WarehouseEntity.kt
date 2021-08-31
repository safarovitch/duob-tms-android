package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = WarehouseEntity.TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class WarehouseEntity (
    @PrimaryKey
    val id: Long,
    val name: String
) {
    companion object {
        const val TABLE_NAME = "warehouses"
    }
}