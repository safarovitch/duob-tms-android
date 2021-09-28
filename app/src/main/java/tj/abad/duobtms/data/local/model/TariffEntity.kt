package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.*
import tj.abad.duobtms.data.local.model.TariffEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Tariff
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class TariffEntity(
    @PrimaryKey
    val id: Long,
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
    val createdDate: Date,
    val updatedDate: Date
) {
    companion object {
        const val TABLE_NAME = "tariffs"
    }

    fun toDto(): Tariff {
        return Tariff(
            id, name, bottomDiscount, bottomMassInCube, cubedPrice, description, kgNegotiatedPrice, kgNormInCube, kgPrice, maxRoadCube, maxRoadMass, maxRoadMassInCube,
            middleDiscount, middleMassInCube, topMassInCube, totalCube, totalMass, cargoTypeId, warehouseId, null, null, createdDate.toString(), updatedDate.toString()
        )
    }
}

data class UserWithPlaylists(
    @Embedded val cc: CustomsCodeEntity,
    @Relation(
        parentColumn = "userId",
        entityColumn = "userCreatorId"
    )
    val playlists: List<TariffEntity>
)