package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ProductEntity

class Product(
    val id: Long?,
    val deleted: Boolean,
    val name: String,
    val defaultValue: Boolean,
    val syncDate: Long = 0L
) {
    fun toEntity(): ProductEntity {
        return ProductEntity(
            id = id ?: 0L,
            deleted = deleted,
            name = name,
            defaultValue = defaultValue
        )
    }
}
