package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ProviderEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Provider
import java.util.*

@Immutable
@Entity(
    tableName = TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["code"]),
        Index(value = ["name"]),
        Index(value = ["deleted"]),
        Index(value = ["code", "deleted"]),
        Index(value = ["name", "deleted"])
    ]
)
data class ProviderEntity(
    @PrimaryKey
    val id: Long? = null,
    val deleted: Boolean,
    val name: String?,
    val address: String? = null,
    val code: String,
    val phoneNumber: String? = null
) {
    companion object {
        const val TABLE_NAME = "providers"
    }

    fun toDto(): Provider {
        return Provider(
            id,
            deleted,
            name,
            address,
            code,
            phoneNumber
        )
    }
}