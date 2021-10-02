package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ProductEntity
import java.util.*

class Product(
    id: Long?,
    val name: String,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate) {
    fun toEntity(): ProductEntity {
        return ProductEntity(
            id = id,
            name = name,
            createdDate = createdDate,
            updatedDate = updatedDate
        )
    }
}
