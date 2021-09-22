package tj.abad.duobtms.data.remote.model

data class Warehouse(
    val id: Long,
    val name: String,
    val updatedDate: String,
    val createdDate: String
)

data class WarehouseObj(
    val content: List<Warehouse>
)
