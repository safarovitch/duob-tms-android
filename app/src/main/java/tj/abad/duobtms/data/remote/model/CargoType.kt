package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.CargoTypeEntity

class CargoType(
    val id: Long?,
    val deleted: Boolean,
    val name: String,
    val defaultValue: Boolean,
    val calculationRateWeight: Boolean,
    val discount: Boolean,
    val manualPrice: Boolean,
    val negotiatedPrice: Boolean,
    val syncDate: Long = 0L
) {
    fun toEntity(): CargoTypeEntity {
        return CargoTypeEntity(
            id = id,
            deleted = deleted,
            name = name,
            defaultValue = defaultValue, calculationRateWeight = calculationRateWeight,
            discount = discount,
            manualPrice = manualPrice,
            negotiatedPrice = negotiatedPrice
        )
    }
}


