package tj.abad.duobtms.data.remote.model

import java.util.*

class Product(
    id: Long,
    val name: String,
    createdDate: String?,
    updatedDate: String?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class ProductObj(
    val content: List<Product>
)
