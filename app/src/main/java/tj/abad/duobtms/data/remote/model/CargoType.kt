package tj.abad.duobtms.data.remote.model

import java.util.*

class CargoType(
    id: Long,
    val name: String,
    val calculationRateWeight: Boolean,
    val discount: Boolean,
    val manualPrice: Boolean,
    val negotiatedPrice: Boolean,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class CargoTypeObj(
    val content: List<CargoType>
)


