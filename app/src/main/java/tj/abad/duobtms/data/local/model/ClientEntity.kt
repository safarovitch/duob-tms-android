package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ClientEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Client
import java.util.*

@Immutable
@Entity(tableName = TABLE_NAME, indices = [(Index(value = ["id"], unique = true))])
data class ClientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val amount: Double,
    val balance: Double,
    val createdDate: Date?,
    val updatedDate: Date?
) {
    companion object {
        const val TABLE_NAME = "clients"
    }

    fun toDto(): Client {
        return Client(
            id,
            name,
            username,
            code,
            phoneNumber,
            address,
            amount,
            balance,
            createdDate,
            updatedDate
        )
    }
}