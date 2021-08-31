package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ProviderEntity.Companion.TABLE_NAME

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class ProviderEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val address: String? = null,
    val code: String,
    val phoneNumber: String? = null
) {
    companion object {
        const val TABLE_NAME = "providers"
    }
}