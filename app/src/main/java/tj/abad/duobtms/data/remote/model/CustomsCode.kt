package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.CustomsCodeEntity
import java.util.*

class CustomsCode(
    id: Long?,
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
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate) {
    fun toEntity(): CustomsCodeEntity {
        return CustomsCodeEntity(
            id = id,
            productId = productId,
            code = code,
            price = price,
            baseRate = baseRate,
            vat = vat,
            totalRate = totalRate,
            description = description,
            unit = unit,
            createdDate = createdDate,
            updatedDate = updatedDate
        )
    }
}
