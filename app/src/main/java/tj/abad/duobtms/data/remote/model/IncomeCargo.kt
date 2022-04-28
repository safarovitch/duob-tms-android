package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.CargoEntity
import tj.abad.duobtms.data.local.model.IncomeCargoEntity
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class IncomeCargo(
    var id: String?,
    val deleted: Boolean,
    val weightCargo: Double,
    val lengthCargo: Double,
    val widthCargo: Double,
    val heightCargo: Double,
    val groupCargo: Boolean,
    val qtyInGroup: Int,
    val typeCalculation: String,
    val priceOne: Double,
    val totalWeight: Double,
    val amount: Double,
    val priceOneVolume: Double,
    val totalVolume: Double,
    val createdBy: Long,
    val discount: Double,
    val productId: Long,
    val customCodeId: Long,
    val warehouseId: Long,
    val clientId: Long,
    val providerId: Long,
    val cargoTypeId: Long,
    val tariffId: Long,
    var cargoTypeDto: CargoType? = null,
    var tariffDto: Tariff? = null,
    var providerDto: Provider? = null,
    var clientDto: Client? = null,
    var cargoDtos: List<Cargo> = listOf(),
    var createdDate: String? = null,
    var updatedDate: String? = null,
    var updatedBy: String? = null,
    val syncDate: Long = 0L,
    val archived: Boolean? = false
) {
    fun toEntity(): IncomeCargoEntity {
        return IncomeCargoEntity(
            UUID = id!!,
            deleted = deleted,
            amount = amount,
            cWeight = weightCargo,
            cWidth = widthCargo,
            cLength = lengthCargo,
            cHeight = heightCargo,
            groupCargo = groupCargo,
            qtyInGroup = qtyInGroup,
            typeCalculation = typeCalculation,
            priceOne = priceOne,
            totalVolume = totalVolume,
            discount = discount,
            totalWeight = totalWeight,
            createdBy = createdBy,
            cargoTypeId = cargoTypeId,
            clientId = clientId,
            priceOneVolume = priceOneVolume,
            productId = productId,
            providerId = providerId,
            tariffId = tariffId,
            warehouseId = warehouseId,
            customCodeId = customCodeId,
            createdDate = if (createdDate == null) LocalDateTime.now() else LocalDateTime.parse(
                createdDate
            ),
            updatedDate = if (updatedDate == null) LocalDateTime.now() else LocalDateTime.parse(
                updatedDate
            ),
            updatedBy = updatedBy,
            archived = archived
        )
    }
}

data class Cargo(
    val id: String,
    var deleted: Boolean,
    val barcode: String,
    val syncDate: Long,
    val incomeCargoId: String,
    val roadId: Long? = null,
    var warehouseId: Long? = null,
    val applicationId: String? = null,
    val description: String = "",
    var status: CargoStatus,
    val createdDate: String,
    val arrivalDate: String? = null,
    val dateOfIssue: String? = null,
    val dateOfReturn: String? = null,
    var cargoStorageId: Long? = null,
    val archived: Boolean? = false
) {
    fun toEntity(): CargoEntity {


        return CargoEntity(
            id = id,
            deleted = deleted,
            incomeCargoId = incomeCargoId,
            barcode = barcode,
            roadId = roadId,
            warehouseId = warehouseId,
            applicationId = applicationId,
            description = description,
            status = status,
            createdDate = createdDate,
            arrivalDate = if(arrivalDate != null) LocalDateTime.parse(arrivalDate, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) else null,
            dateOfIssue = if(dateOfIssue != null) LocalDateTime.parse(dateOfIssue, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) else null,
            dateOfReturn = if(dateOfReturn != null) LocalDateTime.parse(dateOfReturn, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) else null,
            cargoStorageId = cargoStorageId,
            archived = archived
        )
    }
}

data class Pages (
    val pages: Int
)

enum class CargoStatus(val value: String, val description: String) {
    FORMALIZED("formalized", "Груз оформлен"),
    ONROAD("onroad", "Груз в пути"),
    ARRIVED("arrived", "Груз прибыл в конечном складе"),
    ISSUED("issued", "Груз выдан клиенту"),
    PAID("paid", "Оплачен"),
    WAITING("waiting", "В ожидании оплаты"),
    RETURNED("returned", "Возвращен"),
    DRAFT("draft", "Черновик")
}

