package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.RoadEntity

data class Road(
    val id: Long,
    val truckNumber: String,
    val trailerNumber: String?,
    val driverName: String,
    val arrivalDate: String,
    val departureDate: String,
    val road: String,
    val status: Boolean,
    val syncDate: Long = 0L,
    val cargoDtos: List<Cargo> = listOf()
) {
    fun toEntity(): RoadEntity {
        return RoadEntity(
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