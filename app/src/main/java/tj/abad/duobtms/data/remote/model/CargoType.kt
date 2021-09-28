package tj.abad.duobtms.data.remote.model

class CargoType(
    id: Long,
    val name: String,
    val calculationRateWeight: Boolean,
    val discount: Boolean,
    val manualPrice: Boolean,
    val negotiatedPrice: Boolean,
    createdDate: String?,
    updatedDate: String?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class CargoTypeObj(
    val content: List<CargoType>
)


