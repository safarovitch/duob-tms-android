package tj.abad.duobtms.data.remote.model


class Provider(
    id: Long,
    val name: String,
    val address: String? = null,
    val code: String? = null,
    val phoneNumber: String? = null,
    createdDate: String?,
    updatedDate: String?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate)

data class ProviderObj(
    val content: List<Provider>
)
