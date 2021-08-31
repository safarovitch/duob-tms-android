package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.CargoEntity.Companion.TABLE_NAME

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class CargoEntity(
    @PrimaryKey
    val id: Long,
    val barcode: String,
    val incomeCargoId: Long
) {
    companion object {
        const val TABLE_NAME = "cargos"
    }
}