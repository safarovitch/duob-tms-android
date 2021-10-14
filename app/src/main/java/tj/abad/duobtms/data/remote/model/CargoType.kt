package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.CargoTypeEntity
import java.time.LocalDateTime
import java.util.*

class CargoType(
    val id: Long?,
    val name: String,
    val calculationRateWeight: Boolean,
    val discount: Boolean,
    val manualPrice: Boolean,
    val negotiatedPrice: Boolean,
    val syncDate: Long = 0L
) {
    fun toEntity(): CargoTypeEntity {
        return CargoTypeEntity(id = id, name = name, calculationRateWeight = calculationRateWeight, discount = discount,
                    manualPrice = manualPrice, negotiatedPrice = negotiatedPrice)
    }
}


