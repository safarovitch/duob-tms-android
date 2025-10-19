package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.remote.model.CargoType
import java.time.LocalDateTime
import java.util.*

@Immutable
@Entity(
    tableName = CargoTypeEntity.TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["deleted"])
    ]
)
data class CargoTypeEntity(
    @PrimaryKey
    val id: Long? = null,
    val deleted: Boolean,
    val name: String,
    val defaultValue: Boolean,
    val calculationRateWeight: Boolean = false,
    val discount: Boolean = false,
    val manualPrice: Boolean = false,
    val negotiatedPrice: Boolean = false
) {
    companion object {
        const val TABLE_NAME = "cargo_types"
    }

    fun toDto(): CargoType {
        return CargoType(
            id,
            deleted,
            name,
            defaultValue,
            calculationRateWeight,
            discount,
            manualPrice,
            negotiatedPrice
        )
    }
}