package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.EmployeeEntity
import java.util.*

class Employee(
    id: Long?,
    val name: String,
    val username: String,
    val code: String,
    val phoneNumber: String? = null,
    val address: String? = null,
    val warehouseId: Long,
    createdDate: Date?,
    updatedDate: Date?
) : AbstractModel(id, createdDate, updatedDate) {
    fun toEntity(): EmployeeEntity {
        return EmployeeEntity(
            id = id,
            name = name,
            username = username,
            code = code,
            phoneNumber = phoneNumber,
            address = address,
            warehouseId = warehouseId,
            createdDate = createdDate,
            updatedDate = updatedDate
        )
    }
}