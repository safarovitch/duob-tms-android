package tj.abad.duobtms.data.remote.model

import java.time.LocalDate
import java.util.*

data class Client(
    val id: Long,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val amount: Double,
    val balance: Double,
    val createdDate: String,
    val updatedDate: String
)

data class ClientObj(
    val content: List<Client>
)
