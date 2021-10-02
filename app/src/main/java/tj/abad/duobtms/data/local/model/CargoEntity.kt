package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.CargoEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Cargo
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class CargoEntity(
    @PrimaryKey
    val id: String? = null,
    val barcode: String,
    val incomeCargoId: String,
    val createdDate: Date = Date(),
    val updatedDate: Date = Date()
) {
    companion object {
        const val TABLE_NAME = "cargos"
    }

    fun toDto(): Cargo {
        return Cargo(
            id = id!!,
            barcode = barcode,
            incomeCargoId = incomeCargoId,
            syncDate = 0L
        )
    }
}