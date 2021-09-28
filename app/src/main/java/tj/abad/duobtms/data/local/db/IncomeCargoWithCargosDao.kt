package tj.abad.duobtms.data.local.db

import androidx.room.*
import tj.abad.duobtms.data.local.model.IncomeCargoEntity
import tj.abad.duobtms.data.local.model.IncomeCargoWithCargos

@Dao
interface IncomeCargoWithCargosDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: IncomeCargoWithCargos): IncomeCargoWithCargos

    @Transaction
    @Query("SELECT * FROM ${IncomeCargoEntity.TABLE_NAME}")
    fun getProductWithCargoTypes(): List<IncomeCargoWithCargos>
}