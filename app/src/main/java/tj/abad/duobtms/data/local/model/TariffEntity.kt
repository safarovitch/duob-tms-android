package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.TariffEntity.Companion.TABLE_NAME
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
}