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
    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME}")
    fun getProductWithCargoTypes(): List<IncomeCargoWithCargos>

    @Transaction
    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE id = :incomeId")
    fun getIncomeById(incomeId: Long): IncomeCargoWithCargos

//    @Transaction
//    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME} WHERE incomeId = :incomeId")
//    fun getIncomeCargoById(incomeId: Long): IncomeCargoEntity
//
//    @Transaction
//    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE incomeCargoId = :incomeId")
//    fun getCargosByIncomeCargoId(incomeId: Long): List<CargoEntity>
}