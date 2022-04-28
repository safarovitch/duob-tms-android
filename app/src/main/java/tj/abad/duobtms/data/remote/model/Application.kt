package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ApplicationEntity

data class Application(
    val id: String,
    val deleted: Boolean,
    val clientId: Long,
    val amount: Double,
    val status: CargoStatus,
    var numberVehicle: String?,
    val createdById: Long,
    var clientDto: Client? = null,
    val syncDate: Long = 0L,
    val archived: Boolean? = false
) {
    fun toEntity(): ApplicationEntity {
        return ApplicationEntity(
            id = id,
            deleted = deleted,
            clientId = clientId,
            amount = amount,
            numberVehicle = numberVehicle,
            status = status,
            createdById = createdById,
            archived = archived
        )
    }
}