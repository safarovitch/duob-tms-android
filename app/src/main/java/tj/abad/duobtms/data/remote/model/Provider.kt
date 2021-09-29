package tj.abad.duobtms.data.remote.model

import java.util.*


class Provider(
    id: Long,
    val name: String,
    val address: String? = null,
    val code: String? = null,
    val phoneNumber: String? = null,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class ProviderObj(
    val content: List<Provider>
)
