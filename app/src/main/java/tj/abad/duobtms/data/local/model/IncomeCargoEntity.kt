package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.*

@Immutable
@Entity(
    tableName = IncomeCargoEntity.TABLE_NAME,
    indices = [(Index(value = ["id"], unique = true))]
)
data class IncomeCargoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val cWeight: Double,
    val cLength: Double,
    val cWidth: Double,
    val cHeight: Double,
    val groupCargo: Boolean,
    val qtyInGroup: Int,
    val typeCalculation: String,
    val priceOne: Double,
    val totalWeight: Double,
    val amount: Double,
    val priceOneVolume: Double,
    val totalVolume: Double,
    val createdBy: Long,
    val productId: Long,
    val customCodeId: Long,
    val warehouseId: Long,
    val clientId: Long,
    val providerId: Long,
    val cargoTypeId: Long,
    val tariffId: Long,
    val createdDate: Date = Date(),
    val updatedDate: Date = Date()

) {
    companion object {
        const val TABLE_NAME = "income_cargos"
    }
}