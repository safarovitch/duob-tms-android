package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.CustomsCodeEntity

class CustomsCode(
    val id: Long?,
    val productId: Long,
    val code: String,
    val defaultValue: Boolean,
    val price: Double,
    val baseRate: Double,
    val vat: Double,
    val totalRate: Double,
    val description: String,
    val unit: String,
    val productDto: Product?,
    val syncDate: Long = 0L
) {
    fun toEntity(): CustomsCodeEntity {
        return CustomsCodeEntity(
            id = id,
            productId = productId,
            code = code,
            defaultValue = defaultValue,
            price = price,
            baseRate = baseRate,
            vat = vat,
            totalRate = totalRate,
            description = description,
            unit = unit
        )
    }
}
