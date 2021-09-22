package tj.abad.duobtms.data.remote.model

data class IncomeCargo(
    val id: String,
    val wightCargo: Double,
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
    val cargoDtos: List<Cargo>
)

data class Cargo(
    val id: String,
    val barcode: String,
    val syncDate: Long,
    val incomeCargoId: String,
)
