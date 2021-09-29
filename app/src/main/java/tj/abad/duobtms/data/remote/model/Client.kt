package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ClientEntity
import java.time.LocalDate
import java.util.*

class Client(
    id: Long?,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val amount: Double,
    val balance: Double,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate) {
    fun toEntity(): ClientEntity {
        return ClientEntity(
            id = null, name = name, username = username, code = code, phoneNumber = phoneNumber, address = address,
            amount = amount,balance = balance, createdDate = createdDate,  updatedDate = updatedDate
                )
    }
}
