package tj.abad.duobtms.data.remote.model

import java.util.*

data class Product(
    val id: Long,
    val name: String,
    val createdDate: String,
    val updatedDate: String
)

data class ProductObj(
    val content: List<Product>
)
// это нужно для объеденения всех пейджинейшнов

data class Page<T> (
    val content: List<T>
        )
