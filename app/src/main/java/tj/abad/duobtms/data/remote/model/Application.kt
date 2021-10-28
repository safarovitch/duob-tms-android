package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ApplicationEntity
import java.util.*

data class Application(
    val id: String,
    val clientId: Long,
    val amount: Double,
    val status: CargoStatus,
    val createdById: Long,
    var clientDto: Client? = null,
    val syncDate: Long = 0L
) {
    fun toEntity(): ApplicationEntity {
        return ApplicationEntity(id = id, clientId = clientId, amount = amount, status = status, createdById = createdById)
    }
}