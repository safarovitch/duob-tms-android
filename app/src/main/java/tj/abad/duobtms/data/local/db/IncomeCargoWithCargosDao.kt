package tj.abad.duobtms.data.local.db

import androidx.room.*
import tj.abad.duobtms.data.local.model.CargoEntity
import tj.abad.duobtms.data.local.model.IncomeCargoEntity
import tj.abad.duobtms.data.local.model.IncomeCargoWithCargos

@Dao
interface IncomeCargoWithCargosDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: IncomeCargoEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entities: List<CargoEntity>)

    @Transaction
    fun insert(incomeCargoEntity: IncomeCargoEntity, cargoEntities: List<CargoEntity>): String {
        insert(cargoEntities)
        insert(incomeCargoEntity)
        return incomeCargoEntity.UUID
    }

    @Transaction
    @Query("SELECT distinct ic.UUID, ic.* FROM ${IncomeCargoEntity.TABLE_NAME} ic JOIN cargos c ON c.incomeCargoId = ic.UUID WHERE c.warehouseId = :warehouseId")
    fun getAllIncomeCargosWithCargos(warehouseId: Long): List<IncomeCargoEntity>

    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE UUID = :incomeId ")
    fun getIncomeCargoEntityById(incomeId: String): IncomeCargoEntity


    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE UUID = :UUID ")
    fun getIncomeCargoEntityByUUID(UUID: String): IncomeCargoEntity

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE barcode = :barcode ")
    fun getCargoEntityByBarcode(barcode: String): CargoEntity?

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE incomeCargoId = :incomeId ")
    fun getCargoEntitiesByIncomeId(incomeId: String): List<CargoEntity>

    @Transaction
    fun getIncomeCargoById(incomeId: String): IncomeCargoWithCargos {
        val incomeCargoEntity = getIncomeCargoEntityById(incomeId)
        val cargos = getCargoEntitiesByIncomeId(incomeCargoEntity.UUID)
        return IncomeCargoWithCargos(incomeCargoEntity = incomeCargoEntity, cargo = cargos)
    }

    fun getCargoInformationByBarcode(barcode: String): IncomeCargoEntity? {
        val cargo = getCargoEntityByBarcode(barcode)
        return if (cargo != null) getIncomeCargoEntityByUUID(cargo.incomeCargoId) else null

    }
//    @Transaction
//    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE incomeCargoId = :incomeId")
//    fun getCargosByIncomeCargoId(incomeId: Long): List<CargoEntity>
}