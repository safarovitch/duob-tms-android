package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.CustomsCodeEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.CustomsCode
import java.util.*

@Immutable
@Entity(
    tableName = TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["productId"]),
        Index(value = ["deleted"]),
        Index(value = ["productId", "deleted"])
    ]
)
data class CustomsCodeEntity(
    @PrimaryKey
    val id: Long? = null,
    val deleted: Boolean,
    val productId: Long,
    val code: String,
    val defaultValue: Boolean,
    val price: Double,
    val baseRate: Double,
    val vat: Double,
    val totalRate: Double,
    val description: String,
    val unit: String
) {
    companion object {
        const val TABLE_NAME = "customs_codes"
    }

    fun toDto(): CustomsCode {
        return CustomsCode(
            id,
            deleted,
            productId,
            code,
            defaultValue,
            price,
            baseRate,
            vat,
            totalRate,
            description,
            unit,
            null
        )
    }
}