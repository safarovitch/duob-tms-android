package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.CustomsCodeEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.CustomsCode
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class CustomsCodeEntity(
    @PrimaryKey
    val id: Long,
    val productId: Long,
    val code: String,
    val price: Double,
    val baseRate: Double,
    val vat: Double,
    val totalRate: Double,
    val description: String,
    val unit: String,
    val createdDate: Date,
    val updatedDate: Date
) {
    companion object {
        const val TABLE_NAME = "customs_codes"
    }

    fun toDto(): CustomsCode {
        return CustomsCode(
            id,
            productId,
            code,
            price,
            baseRate,
            vat,
            totalRate,
            description,
            unit,
            null,
            createdDate.toString(),
            updatedDate.toString()
        )
    }
}