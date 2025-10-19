package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ProductEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Product

@Immutable
@Entity(
    tableName = TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["name"]),
        Index(value = ["deleted"]),
        Index(value = ["name", "deleted"])
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val deleted: Boolean,
    val name: String,
    val defaultValue: Boolean
) {
    companion object {
        const val TABLE_NAME = "products"
    }

    fun toDto(): Product {
        return Product(id, deleted, name, defaultValue)
    }
}