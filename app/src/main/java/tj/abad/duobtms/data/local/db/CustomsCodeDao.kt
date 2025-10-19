package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.CustomsCodeEntity
import tj.abad.duobtms.data.local.model.WarehouseEntity

@Dao
interface CustomsCodeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: CustomsCodeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CustomsCodeEntity>): List<Long>

    @Query("SELECT * FROM ${CustomsCodeEntity.TABLE_NAME} WHERE deleted = 0")
    suspend fun getAll(): List<CustomsCodeEntity>

    @Query("SELECT * FROM ${CustomsCodeEntity.TABLE_NAME} t WHERE t.id=:id AND t.deleted = 0 ORDER BY t.code")
    fun getCustomsCode(id: Long): Flow<CustomsCodeEntity?>

    @Delete
    suspend fun delete(entity: CustomsCodeEntity): Int
}