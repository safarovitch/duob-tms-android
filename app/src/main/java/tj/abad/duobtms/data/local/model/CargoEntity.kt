package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.CargoEntity.Companion.TABLE_NAME
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class CargoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val barcode: String,
    val incomeCargoId: Long? = null,
    val createdDate: Date = Date(),
    val updatedDate: Date = Date()
) {
    companion object {
        const val TABLE_NAME = "cargos"
    }
}