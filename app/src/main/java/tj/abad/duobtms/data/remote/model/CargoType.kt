package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.CargoTypeEntity
import java.util.*

class CargoType(
    id: Long?,
    val name: String,
    val calculationRateWeight: Boolean,
    val discount: Boolean,
    val manualPrice: Boolean,
    val negotiatedPrice: Boolean,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate) {
    fun toEntity(): CargoTypeEntity {
        return CargoTypeEntity(id = id, name = name, calculationRateWeight = calculationRateWeight, discount = discount,
                    manualPrice = manualPrice, negotiatedPrice = negotiatedPrice, createdDate = createdDate, updatedDate = updatedDate)
    }
}


