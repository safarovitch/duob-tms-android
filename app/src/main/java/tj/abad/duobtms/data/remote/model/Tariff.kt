package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.TariffEntity
import java.util.*

class Tariff(
    val id: Long?,
    val deleted: Boolean,
    val name: String,
    val defaultValue: Boolean,
    val bottomDiscount: Double,
    val bottomMassInCube: Double,
    val cubedPrice: Double,
    val description: String,
    val kgNegotiatedPrice: Double,
    val kgNormInCube: Double,
    val kgPrice: Double,
    val maxRoadCube: Double,
    val maxRoadMass: Double,
    val maxRoadMassInCube: Double,
    val middleDiscount: Double,
    val middleMassInCube: Double,
    val topMassInCube: Double,
    val totalCube: Double,
    val totalMass: Double,
    val warehouseId: Long,
    val warehouseDto: Warehouse?,
    val syncDate: Long = 0L
) {
    fun toEntity(): TariffEntity {
        return TariffEntity(
            id,
            deleted,
            name,
            defaultValue,
            bottomDiscount,
            bottomMassInCube,
            cubedPrice,
            description,
            kgNegotiatedPrice,
            kgNormInCube,
            kgPrice,
            maxRoadCube,
            maxRoadMass,
            maxRoadMassInCube,
            middleDiscount,
            middleMassInCube,
            topMassInCube,
            totalCube,
            totalMass,
            warehouseId
        )
    }
}
