package tj.abad.duobtms.data.local.model

import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.data.remote.model.Client
import tj.abad.duobtms.data.remote.model.CargoStatus

data class ApplicationWithClient(
    // Application fields
    val id: String,
    val deleted: Boolean,
    val clientId: Long,
    val amount: Double,
    val numberVehicle: String?,
    val status: CargoStatus,
    val createdById: Long,
    val archived: Boolean?,
    // Client fields
    val clientName: String?,
    val clientUsername: String?,
    val clientCode: String?,
    val clientPhoneNumber: String?,
    val clientAddress: String?,
    val clientAmount: Double?,
    val clientBalance: Double?
) {
    fun toDto(): Application {
        val application = Application(
            id = id,
            deleted = deleted,
            clientId = clientId,
            amount = amount,
            numberVehicle = numberVehicle,
            status = status,
            createdById = createdById,
            archived = archived
        )
        
        if (clientName != null) {
            application.clientDto = Client(
                id = clientId,
                deleted = false, // Assuming client is not deleted if it exists
                name = clientName,
                username = clientUsername ?: "",
                code = clientCode ?: "",
                phoneNumber = clientPhoneNumber,
                address = clientAddress,
                amount = clientAmount ?: 0.0,
                balance = clientBalance ?: 0.0
            )
        }
        
        return application
    }
}
