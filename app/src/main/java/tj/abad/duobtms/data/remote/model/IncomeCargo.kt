package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.CargoEntity
import tj.abad.duobtms.data.local.model.IncomeCargoEntity
import java.util.*

data class IncomeCargo(
    var id: String?,
    val weightCargo: Double,
    val lengthCargo: Double,
    val widthCargo: Double,
    val heightCargo: Double,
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
    var cargoDtos: List<Cargo> = listOf(),
    val createdDate: Date = Date(),
    val updatedDate: Date = Date()
) {
    fun toEntity(): IncomeCargoEntity {
        return IncomeCargoEntity(
            id = id!!,
            amount = amount,
            cWeight = weightCargo,
            cWidth = widthCargo,
            cLength = lengthCargo,
            cHeight = heightCargo,
            groupCargo = groupCargo,
            qtyInGroup = qtyInGroup,
            typeCalculation = typeCalculation,
            priceOne = priceOne,
            totalVolume = totalVolume,
            totalWeight = totalWeight,
            createdBy = createdBy,
            cargoTypeId = cargoTypeId,
            clientId = clientId,
            priceOneVolume = priceOneVolume,
            productId = productId,
            providerId = providerId,
            tariffId = tariffId,
            warehouseId = warehouseId,
            customCodeId = customCodeId
        )
    }
}

data class Cargo(
    val id: String,
    val barcode: String,
    val syncDate: Long,
    val incomeCargoId: String,
) {
    fun toEntity(): CargoEntity {
        return CargoEntity(
            id = id,
            incomeCargoId = incomeCargoId,
            barcode = barcode,
        )
    }
}
