package tj.abad.duobtms.data.remote.model

import java.util.*

class CustomsCode(
    id: Long,
    val productId: Long,
    val code: String,
    val price: Double,
    val baseRate: Double,
    val vat: Double,
    val totalRate: Double,
    val description: String,
    val unit: String,
    val productDto: Product?,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class CustomsCodeObj(
    val content: List<CustomsCode>
)
