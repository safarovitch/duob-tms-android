package tj.abad.duobtms.data.remote.model

import java.time.LocalDate
import java.util.*

class Client(
    id: Long,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val amount: Double,
    val balance: Double,
    createdDate: String?,
    updatedDate: String?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class ClientObj(
    val content: List<Client>
)
