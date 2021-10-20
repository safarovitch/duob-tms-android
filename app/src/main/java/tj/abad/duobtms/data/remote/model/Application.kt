package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ApplicationEntity
import java.util.*

data class Application(
    val id: String,
    val clientId: Long,
    val amount: Double,
    val cargoIds: List<String>,
    val status: CargoStatus,
    val syncDate: Long = 0L
) {
    fun toEntity(): ApplicationEntity {
        return ApplicationEntity(id = id, clientId = clientId, amount = amount, cargoIds = cargoIds, status = status)
    }
}