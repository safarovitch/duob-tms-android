package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.RoadEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Road
import tj.abad.duobtms.data.repository.RoadStatus

@Immutable
@Entity(
    tableName = TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["status"]),
        Index(value = ["deleted"]),
        Index(value = ["archived"]),
        Index(value = ["status", "deleted"])
    ]
)
data class RoadEntity(
    @PrimaryKey
    val id: Long,
    val deleted: Boolean,
    val truckNumber: String?,
    val trailerNumber: String?,
    val arrivalDate: String,
    val departureDate: String,
    val road: String,
    var status: RoadStatus,
    var archived: Boolean? = false
) {
    companion object {
        const val TABLE_NAME = "roads"
    }

    fun toDto(): Road {
        return Road(
            id = id,
            deleted = deleted,
            truckNumber = truckNumber,
            trailerNumber = trailerNumber,
            arrivalDate = arrivalDate,
            departureDate = departureDate,
            road = road,
            status = status,
            archived = archived
        )
    }
}