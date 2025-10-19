package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.TariffEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Tariff

@Immutable
@Entity(
    tableName = TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["warehouseId"]),
        Index(value = ["deleted"]),
        Index(value = ["warehouseId", "deleted"])
    ]
)
data class TariffEntity(
    @PrimaryKey
    val id: Long? = null,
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
    val warehouseId: Long
) {
    companion object {
        const val TABLE_NAME = "tariffs"
    }

    fun toDto(): Tariff {
        return Tariff(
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
            warehouseId,
            null
        )
    }
}