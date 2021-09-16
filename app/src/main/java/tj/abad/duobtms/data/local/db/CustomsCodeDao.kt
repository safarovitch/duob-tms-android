package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.CustomsCodeEntity
import tj.abad.duobtms.data.local.model.WarehouseEntity

@Dao
interface CustomsCodeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: CustomsCodeEntity): Long

    @Query("SELECT * FROM ${CustomsCodeEntity.TABLE_NAME}")
    fun getAll(): Flow<List<CustomsCodeEntity>>

    @Query("SELECT * FROM ${CustomsCodeEntity.TABLE_NAME} t WHERE t.id=:id ORDER BY t.code")
    fun getCustomsCode(id: Long): Flow<CustomsCodeEntity?>

    @Delete
    suspend fun delete(entity: CustomsCodeEntity): Int
}