package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.ProviderEntity
import java.util.*


class Provider(
    val id: Long?,
    val deleted: Boolean,
    val name: String?,
    val address: String? = null,
    val code: String,
    val phoneNumber: String? = null,
    val syncDate: Long = 0L
) {
    fun toEntity(): ProviderEntity {
        return ProviderEntity(
            id = id,
            deleted = deleted,
            name = name,
            address = address,
            code = code,
            phoneNumber = phoneNumber
        )
    }
}
