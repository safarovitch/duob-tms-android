package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.EmployeeEntity
import java.util.*

class Employee(
    val id: Long?,
    val deleted: Boolean,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val warehouseId: Long,
    val syncDate: Long = 0L
) {
    fun toEntity(): EmployeeEntity {
        return EmployeeEntity(
            id = id,
            deleted = deleted,
            name = name,
            username = username,
            code = code,
            phoneNumber = phoneNumber,
            address = address,
            warehouseId = warehouseId
        )
    }
}