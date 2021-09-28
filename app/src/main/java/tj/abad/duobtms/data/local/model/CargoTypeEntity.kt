package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.remote.model.CargoType
import java.util.*

@Immutable
@Entity(tableName = CargoTypeEntity.TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class CargoTypeEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val calculationRateWeight: Boolean = false,
    val discount: Boolean = false,
    val manualPrice: Boolean = false,
    val negotiatedPrice: Boolean = false,
    val createdDate: Date,
    val updatedDate: Date
) {
    companion object {
        const val TABLE_NAME = "cargo_types"
    }

    fun toDto(): CargoType {
        return CargoType(
            id,
            name,
            calculationRateWeight,
            discount,
            manualPrice,
            negotiatedPrice,
            createdDate.toString(),
            updatedDate.toString()
        )
    }
}