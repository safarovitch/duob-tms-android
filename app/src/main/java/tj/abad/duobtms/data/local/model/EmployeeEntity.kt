package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.EmployeeEntity.Companion.TABLE_NAME
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class EmployeeEntity(
    @PrimaryKey
    val id: Long?,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val warehouseId: Long,
    val createdDate: Date?,
    val updatedDate: Date?
) {
    companion object {
        const val TABLE_NAME = "employees"
    }
}