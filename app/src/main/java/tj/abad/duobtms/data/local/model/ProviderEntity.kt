package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ProviderEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Provider
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class ProviderEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val address: String? = null,
    val code: String,
    val phoneNumber: String? = null,
    val createdDate: Date,
    val updatedDate: Date
) {
    companion object {
        const val TABLE_NAME = "providers"
    }

    fun toDto(): Provider {
        return Provider(
            id,
            name,
            address,
            code,
            phoneNumber,
            createdDate.toString(),
            updatedDate.toString()
        )
    }
}