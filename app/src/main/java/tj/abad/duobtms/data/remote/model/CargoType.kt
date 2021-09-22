package tj.abad.duobtms.data.remote.model

data class CargoType(
    val id: Long,
    val name: String,
    val calculationRateWeight: Boolean,
    val discount: Boolean,
    val manualPrice: Boolean,
    val negotiatedPrice: Boolean,
    val createdDate: String,
    val updatedDate: String
)

data class CargoTypeObj(
    val content: List<CargoType>
)


