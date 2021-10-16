package tj.abad.duobtms.ui.model

data class IncomeCargo(
    val id: Long,
    val cWeight: String,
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
    val syncDate: Long
)