package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ProductEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Product
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class ProductEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val createdDate: Date,
    val updatedDate: Date
) {
    companion object {
        const val TABLE_NAME = "products"
    }

    fun toDto(): Product {
        return Product(id,name,createdDate.toString(),updatedDate.toString())
    }
}