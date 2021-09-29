package tj.abad.duobtms.data.remote.model

import java.util.*

class Tariff(
    id: Long,
    val name: String,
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
    val cargoTypeId: Long,
    val warehouseId: Long,
    val cargoTypeDto: CargoType?,
    val warehouseDto: Warehouse?,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class TariffObj(
    val content: List<Tariff>
)
