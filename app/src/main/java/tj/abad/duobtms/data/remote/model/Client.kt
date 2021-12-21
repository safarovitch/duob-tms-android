package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ClientEntity
import java.time.LocalDate
import java.util.*

class Client(
    val id: Long?,
    val deleted: Boolean,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val amount: Double,
    val balance: Double,
    val syncDate: Long = 0L
) {
    fun toEntity(): ClientEntity {
        return ClientEntity(
            id = id, deleted = deleted, name = name, username = username, code = code, phoneNumber = phoneNumber, address = address,
            amount = amount,balance = balance)
    }
}
