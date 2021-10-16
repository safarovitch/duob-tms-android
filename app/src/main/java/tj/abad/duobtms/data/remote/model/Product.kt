package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ProductEntity
import java.util.*

class Product(
    val id: Long?,
    val name: String,
    val syncDate: Long = 0L
) {
    fun toEntity(): ProductEntity {
        return ProductEntity(
            id = id,
            name = name
        )
    }
}
