package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.WarehouseEntity
import java.util.*

class Warehouse(
    id: Long?,
    val name: String,
    updatedDate: Date?,
    createdDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate) {
    fun toEntity(): WarehouseEntity {
        return WarehouseEntity(
            id = id, name = name, createdDate = createdDate, updatedDate = updatedDate
        )
    }
}
