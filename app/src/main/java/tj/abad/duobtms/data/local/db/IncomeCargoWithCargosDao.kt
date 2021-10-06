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
    fun insert(incomeCargoEntity: IncomeCargoEntity, cargoEntities: List<CargoEntity>): Long {
        insert(cargoEntities)
        return insert(incomeCargoEntity)
    }

    @Transaction
    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} inc JOIN ${CargoEntity.TABLE_NAME} car ON inc.UUID = car.incomeCargoId")
    fun getAllIncomeCargosWithCargos(): List<IncomeCargoWithCargos>

    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE id = :incomeId ")
    fun getIncomeCargoEntityById(incomeId: Long): IncomeCargoEntity


    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE UUID = :UUID ")
    fun getIncomeCargoEntityByUUID(UUID: String): IncomeCargoEntity

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE barcode = :barcode ")
    fun getCargoEntityByBarcode(barcode: String): CargoEntity

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE incomeCargoId = :incomeId ")
    fun getCargoEntitiesByIncomeId(incomeId: String): List<CargoEntity>

    @Transaction
    fun getIncomeCargoById(incomeId: Long): IncomeCargoWithCargos {
        val incomeCargoEntity = getIncomeCargoEntityById(incomeId)
        val cargos = getCargoEntitiesByIncomeId(incomeCargoEntity.UUID)
        return IncomeCargoWithCargos(incomeCargoEntity = incomeCargoEntity, cargo = cargos)
    }

    fun getCargoInformationByBarcode(barcode: String): IncomeCargoEntity {
        val cargo = getCargoEntityByBarcode(barcode)
        return getIncomeCargoEntityByUUID(cargo.incomeCargoId)

    }
//    @Transaction
//    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE incomeCargoId = :incomeId")
//    fun getCargosByIncomeCargoId(incomeId: Long): List<CargoEntity>
}