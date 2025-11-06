package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.CargoEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.CargoStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Immutable
@Entity(
    tableName = TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["barcode"]),
        Index(value = ["incomeCargoId"]),
        Index(value = ["roadId"]),
        Index(value = ["applicationId"]),
        Index(value = ["warehouseId"]),
        Index(value = ["deleted"]),
        Index(value = ["syncStatus"]),
        Index(value = ["barcode", "deleted"]),
        Index(value = ["incomeCargoId", "deleted"]),
        Index(value = ["roadId", "deleted"]),
        Index(value = ["applicationId", "deleted"]),
        Index(value = ["syncStatus", "deleted"])
    ]
)
data class CargoEntity(
    @PrimaryKey
    val id: String,
    val deleted: Boolean,
    val barcode: String,
    val incomeCargoId: String,
    var roadId: Long? = null,
    var warehouseId: Long? = null,
    var applicationId: String? = null,
    var description: String = "",
    var status: CargoStatus,
    var createdDate: String,
    var arrivalDate: LocalDateTime? = null,
    var dateOfIssue: LocalDateTime? = null,
    var dateOfReturn: LocalDateTime? = null,
    var cargoStorageId: Long? = null,
    var archived: Boolean? = false,
    var syncStatus: SyncStatus = SyncStatus.NOT_SYNCED,
    var lastSyncAttempt: Long? = null
) {
    companion object {
        const val TABLE_NAME = "cargos"
    }

    fun toDto(): Cargo {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        return Cargo(
            id = id,
            deleted = deleted,
            barcode = barcode,
            incomeCargoId = incomeCargoId,
            roadId = roadId,
            warehouseId = warehouseId,
            applicationId = applicationId,
            description = description,
            syncDate = 0L,
            status = status,
            createdDate = createdDate,
            arrivalDate = arrivalDate?.format(dateFormatter),
            dateOfIssue = dateOfIssue?.format(dateFormatter),
            dateOfReturn = dateOfReturn?.format(dateFormatter),
            cargoStorageId = cargoStorageId,
            archived = archived
        )
    }
}