package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ApplicationEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.data.remote.model.CargoStatus
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class ApplicationEntity(
    @PrimaryKey
    val id: String,
    val clientId: Long,
    val amount: Double,
    var status: CargoStatus,
    val createdById: Long
) {
    companion object {
        const val TABLE_NAME = "applications"
    }

    fun toDto(): Application {
        return Application(id = id, clientId = clientId, amount = amount, status = status, createdById = createdById)
    }
}