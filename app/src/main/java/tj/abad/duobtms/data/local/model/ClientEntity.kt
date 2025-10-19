package tj.abad.duobtms.data.local.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import tj.abad.duobtms.data.local.model.ClientEntity.Companion.TABLE_NAME
import tj.abad.duobtms.data.remote.model.Client
import java.time.LocalDateTime
import java.util.*

@Immutable
@Entity(
    tableName = TABLE_NAME, 
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["code"]),
        Index(value = ["deleted"]),
        Index(value = ["code", "deleted"])
    ]
)
data class ClientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val deleted: Boolean,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val amount: Double,
    val balance: Double
) {
    companion object {
        const val TABLE_NAME = "clients"
    }

    fun toDto(): Client {
        return Client(
            id,
            deleted,
            name,
            username,
            code,
            phoneNumber,
            address,
            amount,
            balance
        )
    }
}