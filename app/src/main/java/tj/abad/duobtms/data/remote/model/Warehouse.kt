package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.WarehouseEntity
import java.util.*

class Warehouse(
    val id: Long?,
    val name: String,
    val syncDate: Long = 0L
) {
    fun toEntity(): WarehouseEntity {
        return WarehouseEntity(
            id = id, name = name
        )
    }
}
