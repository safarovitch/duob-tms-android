package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.RoadEntity
import tj.abad.duobtms.data.repository.RoadStatus

data class Road(
    val id: Long,
    val deleted: Boolean,
    val truckNumber: String?,
    val trailerNumber: String?,
    val arrivalDate: String,
    val departureDate: String,
    val road: String,
    val status: RoadStatus,
    val syncDate: Long = 0L,
    val cargoDtos: List<Cargo> = listOf(),
    val archived: Boolean? = false
) {
    fun toEntity(): RoadEntity {
        return RoadEntity(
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