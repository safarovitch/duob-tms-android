package tj.abad.duobtms.data.local.db

import androidx.room.*
import tj.abad.duobtms.data.local.model.CargoEntity
import tj.abad.duobtms.data.local.model.CargoWithIncomeCargoAndClient
import tj.abad.duobtms.data.local.model.IncomeCargoEntity
import tj.abad.duobtms.data.local.model.IncomeCargoWithCargos
import tj.abad.duobtms.data.local.model.SyncStatus

@Dao
interface IncomeCargoWithCargosDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: IncomeCargoEntity): Long

    @Query("DELETE FROM ${IncomeCargoEntity.TABLE_NAME} WHERE archived = 1")
    suspend fun deleteArchived()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllIncomeCargos(entities: List<IncomeCargoEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCargos(entities: List<CargoEntity>): List<Long>

    @Transaction
    suspend fun insert(incomeCargoEntity: IncomeCargoEntity, cargoEntities: List<CargoEntity>): String {
        insertAllCargos(cargoEntities)
        insert(incomeCargoEntity)
        return incomeCargoEntity.UUID
    }

    @Transaction
    @Query("SELECT distinct ic.UUID, ic.* FROM ${IncomeCargoEntity.TABLE_NAME} ic JOIN cargos c ON c.incomeCargoId = ic.UUID WHERE c.warehouseId = :warehouseId AND ic.deleted = 0")
    suspend fun getAllIncomeCargosWithCargos(warehouseId: Long): List<IncomeCargoEntity>

    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE UUID = :incomeId AND deleted = 0")
    fun getIncomeCargoEntityById(incomeId: String): IncomeCargoEntity


    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE UUID = :UUID AND deleted = 0")
    suspend fun getIncomeCargoEntityByUUID(UUID: String): IncomeCargoEntity

    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE UUID = :UUID")
    fun getIncomeCargoEntityByUUIDForSync(UUID: String): IncomeCargoEntity

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE barcode = :barcode AND deleted = 0")
    suspend fun getCargoEntityByBarcode(barcode: String): CargoEntity?

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE barcode = :barcode ")
    fun getCargoEntityByBarcodeForSync(barcode: String): CargoEntity?

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE incomeCargoId = :incomeId AND deleted = 0")
    suspend fun getCargoEntitiesByIncomeId(incomeId: String): List<CargoEntity>

    @Transaction
    suspend fun getIncomeCargoById(incomeId: String): IncomeCargoWithCargos {
        val incomeCargoEntity = getIncomeCargoEntityById(incomeId)
        val cargos = getCargoEntitiesByIncomeId(incomeCargoEntity.UUID)
        return IncomeCargoWithCargos(incomeCargoEntity = incomeCargoEntity, cargo = cargos)
    }

    suspend fun getCargoInformationByBarcode(barcode: String): IncomeCargoEntity? {
        val cargo = getCargoEntityByBarcode(barcode)
        return if (cargo != null) getIncomeCargoEntityByUUID(cargo.incomeCargoId) else null
    }

    @Query("""
        SELECT c.id, c.deleted, c.barcode, c.incomeCargoId, c.roadId, c.warehouseId, c.applicationId, 
               c.description, c.status, c.createdDate as cargoCreatedDate, c.arrivalDate, c.dateOfIssue, 
               c.dateOfReturn, c.cargoStorageId, c.archived as cargoArchived,
               ic.UUID, ic.cWeight, ic.cLength, ic.cWidth, ic.cHeight, ic.groupCargo, ic.qtyInGroup, 
               ic.typeCalculation, ic.priceOne, ic.totalWeight, ic.discount, ic.amount, ic.priceOneVolume, 
               ic.totalVolume, ic.createdBy, ic.productId, ic.customCodeId, ic.clientId as incomeClientId, 
               ic.providerId, ic.cargoTypeId, ic.tariffId, ic.createdDate as incomeCreatedDate, 
               ic.updatedDate, ic.updatedBy, ic.archived,
               cl.name as clientName, cl.username as clientUsername, cl.code as clientCode,
               cl.phoneNumber as clientPhoneNumber, cl.address as clientAddress,
               cl.amount as clientAmount, cl.balance as clientBalance
        FROM ${CargoEntity.TABLE_NAME} c
        JOIN ${IncomeCargoEntity.TABLE_NAME} ic ON c.incomeCargoId = ic.UUID
        LEFT JOIN ${tj.abad.duobtms.data.local.model.ClientEntity.TABLE_NAME} cl ON ic.clientId = cl.id
        WHERE c.applicationId = :applicationId AND c.deleted = 0 AND ic.deleted = 0
        ORDER BY c.id DESC
    """)
    suspend fun getCargosWithIncomeCargoAndClient(applicationId: String): List<CargoWithIncomeCargoAndClient>

    @Query("""
        SELECT c.id, c.deleted, c.barcode, c.incomeCargoId, c.roadId, c.warehouseId, c.applicationId, 
               c.description, c.status, c.createdDate as cargoCreatedDate, c.arrivalDate, c.dateOfIssue, 
               c.dateOfReturn, c.cargoStorageId, c.archived as cargoArchived,
               ic.UUID, ic.cWeight, ic.cLength, ic.cWidth, ic.cHeight, ic.groupCargo, ic.qtyInGroup, 
               ic.typeCalculation, ic.priceOne, ic.totalWeight, ic.discount, ic.amount, ic.priceOneVolume, 
               ic.totalVolume, ic.createdBy, ic.productId, ic.customCodeId, ic.clientId as incomeClientId, 
               ic.providerId, ic.cargoTypeId, ic.tariffId, ic.createdDate as incomeCreatedDate, 
               ic.updatedDate, ic.updatedBy, ic.archived,
               cl.name as clientName, cl.username as clientUsername, cl.code as clientCode,
               cl.phoneNumber as clientPhoneNumber, cl.address as clientAddress,
               cl.amount as clientAmount, cl.balance as clientBalance
        FROM ${CargoEntity.TABLE_NAME} c
        JOIN ${IncomeCargoEntity.TABLE_NAME} ic ON c.incomeCargoId = ic.UUID
        LEFT JOIN ${tj.abad.duobtms.data.local.model.ClientEntity.TABLE_NAME} cl ON ic.clientId = cl.id
        WHERE c.roadId = :roadId AND c.deleted = 0 AND ic.deleted = 0
        ORDER BY c.id DESC
    """)
    suspend fun getCargosByRoadIdWithIncomeCargoAndClient(roadId: Long): List<CargoWithIncomeCargoAndClient>

    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE deleted = 0 AND (syncStatus != :syncedStatus OR syncStatus IS NULL)")
    suspend fun getUnsyncedIncomeCargos(syncedStatus: SyncStatus = SyncStatus.SYNCED): List<IncomeCargoEntity>
    
    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE deleted = 0 AND syncStatus = :syncStatus AND lastSyncAttempt IS NOT NULL AND lastSyncAttempt < :timeThreshold")
    suspend fun getStuckSyncingIncomeCargos(syncStatus: SyncStatus, timeThreshold: Long): List<IncomeCargoEntity>
    
    @Query("UPDATE ${IncomeCargoEntity.TABLE_NAME} SET syncStatus = :newStatus WHERE UUID IN (:ids)")
    suspend fun updateSyncStatus(ids: List<String>, newStatus: SyncStatus)
//    @Transaction
//    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE incomeCargoId = :incomeId")
//    fun getCargosByIncomeCargoId(incomeId: Long): List<CargoEntity>
}