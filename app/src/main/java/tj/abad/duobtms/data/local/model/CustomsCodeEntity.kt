package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.CustomsCodeEntity.Companion.TABLE_NAME

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class CustomsCodeEntity(
    @PrimaryKey
    val id: Long,
    val productId: Long,
    val name: String,
    val calculationRateWeight: Boolean = false,
    val discount: Boolean = false,
    val manualPrice: Boolean = false,
    val negotiatedPrice: Boolean = false
) {
    companion object {
        const val TABLE_NAME = "customs_codes"
    }
}