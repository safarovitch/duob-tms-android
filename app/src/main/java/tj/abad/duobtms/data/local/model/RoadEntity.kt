package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.RoadEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Road

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class RoadEntity(
    @PrimaryKey
    val id: Long,
    val truckNumber: String,
    val trailerNumber: String?,
    val driverName: String,
    val arrivalDate: String,
    val departureDate: String,
    val road: String,
    val status: Boolean
) {
    companion object {
        const val TABLE_NAME = "roads"
    }

    fun toDto(): Road {
        return Road(
            id = id,
            truckNumber = truckNumber,
            trailerNumber = trailerNumber,
            driverName = driverName,
            arrivalDate = arrivalDate,
            departureDate = departureDate,
            road = road,
            status = status
        )
    }
}