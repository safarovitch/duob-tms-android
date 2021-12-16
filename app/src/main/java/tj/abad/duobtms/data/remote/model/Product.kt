package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ProductEntity

class Product(
    val id: Long?,
    val name: String,
    val defaultValue: Boolean,
    val syncDate: Long = 0L
) {
    fun toEntity(): ProductEntity {
        return ProductEntity(
            id = id,
            name = name,
            defaultValue = defaultValue
        )
    }
}
