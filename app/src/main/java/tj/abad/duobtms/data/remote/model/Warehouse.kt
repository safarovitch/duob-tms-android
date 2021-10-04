package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.WarehouseEntity
import java.util.*

class Warehouse(
    val id: Long?,
    val name: String
) {
    fun toEntity(): WarehouseEntity {
        return WarehouseEntity(
            id = id, name = name
        )
    }
}
