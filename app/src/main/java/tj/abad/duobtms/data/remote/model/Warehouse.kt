package tj.abad.duobtms.data.remote.model

import java.util.*

class Warehouse(
    id: Long,
    val name: String,
    updatedDate: Date?,
    createdDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class WarehouseObj(
    val content: List<Warehouse>
)
