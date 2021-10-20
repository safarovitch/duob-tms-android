package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import tj.abad.duobtms.data.local.model.ApplicationEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.data.remote.model.CargoStatus
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
class   ApplicationEntity(
    val id: String,
    val clientId: Long,
    val cargoIds: List<String>,
    val amount: Double,
    var status: CargoStatus
) {
    companion object {
        const val TABLE_NAME = "applications"
    }

    fun toDto(): Application {
        return Application(id = id, clientId = clientId, cargoIds = cargoIds, amount = amount, status = status)
    }
}