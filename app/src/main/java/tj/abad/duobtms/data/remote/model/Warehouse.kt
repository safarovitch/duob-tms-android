package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.WarehouseEntity

class Warehouse(
    val id: Long?,
    val deleted: Boolean,
    val name: String,
    val destination: Boolean,
    val syncDate: Long = 0L
) {
    fun toEntity(): WarehouseEntity {
        return WarehouseEntity(
            id = id, name = name, destination = destination, deleted = deleted
        )
    }
}
