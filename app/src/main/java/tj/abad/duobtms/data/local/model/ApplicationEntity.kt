package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ApplicationEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.data.remote.model.CargoStatus

@Immutable
@Entity(
    tableName = TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["clientId"]),
        Index(value = ["status"]),
        Index(value = ["deleted"]),
        Index(value = ["archived"]),
        Index(value = ["syncStatus"]),
        Index(value = ["clientId", "status", "deleted"]),
        Index(value = ["status", "deleted"]),
        Index(value = ["syncStatus", "deleted"])
    ]
)
data class ApplicationEntity(
    @PrimaryKey
    val id: String,
    val deleted: Boolean,
    val clientId: Long,
    var amount: Double,
    var numberVehicle: String?,
    var status: CargoStatus,
    val createdById: Long,
    var archived: Boolean? = false,
    var syncStatus: SyncStatus = SyncStatus.NOT_SYNCED,
    var lastSyncAttempt: Long? = null
) {
    companion object {
        const val TABLE_NAME = "applications"
    }

    fun toDto(): Application {
        return Application(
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