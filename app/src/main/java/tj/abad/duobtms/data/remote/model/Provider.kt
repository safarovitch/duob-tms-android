package tj.abad.duobtms.data.remote.model


data class Provider(
    val id: Long,
    val name: String,
    val address: String? = null,
    val code: String,
    val phoneNumber: String? = null,
    val createdDate: String,
    val updatedDate: String
)

data class ProviderObj(
    val content: List<Provider>
)
