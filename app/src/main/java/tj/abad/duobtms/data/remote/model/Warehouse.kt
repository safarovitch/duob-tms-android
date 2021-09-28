package tj.abad.duobtms.data.remote.model

class Warehouse(
    id: Long,
    val name: String,
    updatedDate: String?,
    createdDate: String?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class WarehouseObj(
    val content: List<Warehouse>
)
