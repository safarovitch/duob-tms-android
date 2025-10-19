package tj.abad.duobtms.data.local.model

import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.Client
import tj.abad.duobtms.data.remote.model.CargoStatus
import tj.abad.duobtms.data.remote.model.IncomeCargo
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class CargoWithIncomeCargoAndClient(
    // Cargo fields
    val id: String,
    val deleted: Boolean,
    val barcode: String,
    val incomeCargoId: String,
    val roadId: Long?,
    val warehouseId: Long?,
    val applicationId: String?,
    val description: String,
    val status: CargoStatus,
    val cargoCreatedDate: String,
    val arrivalDate: LocalDateTime?,
    val dateOfIssue: LocalDateTime?,
    val dateOfReturn: LocalDateTime?,
    val cargoStorageId: Long?,
    val cargoArchived: Boolean?,
    // IncomeCargo fields
    val UUID: String,
    val cWeight: Double,
    val cLength: Double,
    val cWidth: Double,
    val cHeight: Double,
    val groupCargo: Boolean,
    val qtyInGroup: Int,
    val typeCalculation: String,
    val priceOne: Double,
    val totalWeight: Double,
    val discount: Double,
    val amount: Double,
    val priceOneVolume: Double,
    val totalVolume: Double,
    val createdBy: Long,
    val productId: Long,
    val customCodeId: Long,
    val incomeClientId: Long,
    val providerId: Long,
    val cargoTypeId: Long,
    val tariffId: Long,
    val incomeCreatedDate: LocalDateTime,
    val updatedDate: LocalDateTime,
    val updatedBy: String?,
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
    fun toIncomeCargo(): IncomeCargo {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
        val incomeCargo = IncomeCargo(
            id = UUID,
            deleted = deleted,
            weightCargo = cWeight,
            lengthCargo = cLength,
            widthCargo = cWidth,
            heightCargo = cHeight,
            groupCargo = groupCargo,
            qtyInGroup = qtyInGroup,
            typeCalculation = typeCalculation,
            priceOne = priceOne,
            totalWeight = totalWeight,
            discount = discount,
            amount = amount,
            priceOneVolume = priceOneVolume,
            totalVolume = totalVolume,
            createdBy = createdBy,
            productId = productId,
            customCodeId = customCodeId,
            warehouseId = warehouseId ?: 0L,
            clientId = incomeClientId,
            providerId = providerId,
            cargoTypeId = cargoTypeId,
            tariffId = tariffId,
            createdDate = incomeCreatedDate.format(dateFormatter),
            updatedDate = updatedDate.format(dateFormatter),
            updatedBy = updatedBy,
            archived = archived
        )
        
        // Add client information if available
        if (clientName != null) {
            incomeCargo.clientDto = Client(
                id = incomeClientId,
                deleted = false,
                name = clientName,
                username = clientUsername ?: "",
                code = clientCode ?: "",
                phoneNumber = clientPhoneNumber,
                address = clientAddress,
                amount = clientAmount ?: 0.0,
                balance = clientBalance ?: 0.0
            )
        }
        
        // Add cargo information
        incomeCargo.cargoDtos = listOf(
            Cargo(
                id = id,
                deleted = deleted,
                barcode = barcode,
                incomeCargoId = incomeCargoId,
                roadId = roadId,
                warehouseId = warehouseId,
                applicationId = applicationId,
                description = description,
                syncDate = 0L,
                status = status,
                createdDate = cargoCreatedDate,
                arrivalDate = arrivalDate?.format(dateFormatter),
                dateOfIssue = dateOfIssue?.format(dateFormatter),
                dateOfReturn = dateOfReturn?.format(dateFormatter),
                cargoStorageId = cargoStorageId,
                archived = cargoArchived
            )
        )
        
        return incomeCargo
    }
}
