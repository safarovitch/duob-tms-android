package tj.abad.duobtms.data.local.model

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.remote.model.IncomeCargo
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Immutable
@Entity(
    tableName = IncomeCargoEntity.TABLE_NAME,
    indices = [(Index(value = ["id"], unique = true))]
)
data class IncomeCargoEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,

    val UUID: String,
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
    val createdDate: LocalDateTime,
    val updatedDate: LocalDateTime

) {
    companion object {
        const val TABLE_NAME = "income_cargos"
    }

    fun toDto(): IncomeCargo {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        return   IncomeCargo(
            id = UUID,
            weightCargo = cWeight,
            widthCargo = cWidth,
            lengthCargo = cLength,
            heightCargo = cHeight,
            groupCargo = groupCargo,
            qtyInGroup = qtyInGroup,
            typeCalculation = typeCalculation,
            priceOne = priceOne,
            totalWeight = totalWeight,
            totalVolume = totalVolume,
            amount = amount,
            createdBy = createdBy,
            productId = productId,
            providerId = providerId,
            customCodeId = customCodeId,
            warehouseId = warehouseId,
            clientId = clientId,
            cargoTypeId = cargoTypeId,
            tariffId = tariffId,
            priceOneVolume = priceOneVolume,
            createdDate = createdDate.format(dateFormatter),
            updatedDate = updatedDate.format(dateFormatter)
        )
    }
}