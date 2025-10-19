package tj.abad.duobtms.data.local.db

import androidx.room.*
import tj.abad.duobtms.data.local.model.CargoEntity
import tj.abad.duobtms.data.local.model.IncomeCargoEntity
import tj.abad.duobtms.data.local.model.IncomeCargoWithCargos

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
//    @Transaction
//    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE incomeCargoId = :incomeId")
//    fun getCargosByIncomeCargoId(incomeId: Long): List<CargoEntity>
}