package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ProviderEntity
import java.util.*


class Provider(
    id: Long?,
    val name: String,
    val address: String? = null,
    val code: String,
    val phoneNumber: String? = null,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id = id, createdDate = createdDate, updatedDate = updatedDate) {
    fun toEntity(): ProviderEntity {
        return ProviderEntity(
            id = id,
            name = name,
            address = address,
            code = code,
            phoneNumber = phoneNumber,
            createdDate = createdDate,
            updatedDate = updatedDate
        )
    }
}
