package tj.abad.duobtms.data.remote.model

data class CargoCalculationModel(
    val typeCalculation: String,
    val priceOne: Double,
    val totalWeight: Double,
    val priceOneVolume: Double,
    val totalVolume: Double,
    val volume: Double,
    val totalPrice: Double,
    val discount: Double
)
