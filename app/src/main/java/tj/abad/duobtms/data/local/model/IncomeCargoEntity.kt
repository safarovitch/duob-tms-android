package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.remote.model.IncomeCargo
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Immutable
@Entity(
    tableName = IncomeCargoEntity.TABLE_NAME,
    indices = [
        Index(value = ["UUID"], unique = true),
        Index(value = ["warehouseId"]),
        Index(value = ["clientId"]),
        Index(value = ["deleted"]),
        Index(value = ["archived"]),
        Index(value = ["syncStatus"]),
        Index(value = ["warehouseId", "deleted"]),
        Index(value = ["clientId", "deleted"]),
        Index(value = ["deleted", "archived"]),
        Index(value = ["syncStatus", "deleted"])
    ]
)
data class IncomeCargoEntity (
    @PrimaryKey
    val UUID: String,
    var deleted: Boolean,
    var cWeight: Double,
    var cLength: Double,
    var cWidth: Double,
    var cHeight: Double,
    val groupCargo: Boolean,
    var qtyInGroup: Int,
    val typeCalculation: String,
    var priceOne: Double,
    var totalWeight: Double,
    var discount: Double,
    var amount: Double,
    var priceOneVolume: Double,
    var totalVolume: Double,
    val createdBy: Long,
    val productId: Long,
    val customCodeId: Long,
    val warehouseId: Long,
    val clientId: Long,
    val providerId: Long,
    val cargoTypeId: Long,
    val tariffId: Long,
    val createdDate: LocalDateTime,
    var updatedDate: LocalDateTime,
    var updatedBy: String? = null,
    var archived: Boolean? = false,
    var syncStatus: SyncStatus = SyncStatus.NOT_SYNCED,
    var lastSyncAttempt: Long? = null

) {
    companion object {
        const val TABLE_NAME = "income_cargos"
    }

    fun toDto(): IncomeCargo {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        return   IncomeCargo(
            id = UUID,
            deleted = deleted,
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
            discount = discount,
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
            updatedDate = updatedDate.format(dateFormatter),
            updatedBy = updatedBy,
            archived = archived
        )
    }
}