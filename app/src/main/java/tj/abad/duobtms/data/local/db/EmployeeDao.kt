package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.EmployeeEntity
import tj.abad.duobtms.data.local.model.ProviderEntity
import tj.abad.duobtms.data.local.model.WarehouseEntity

@Dao
interface EmployeeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: EmployeeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<EmployeeEntity>): List<Long>

    @Query("SELECT * FROM ${EmployeeEntity.TABLE_NAME} WHERE deleted = 0")
    fun getAll(): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM ${EmployeeEntity.TABLE_NAME} t WHERE t.id=:charId AND t.deleted = 0 ORDER BY t.name")
    fun getProvider(charId: Long): Flow<EmployeeEntity?>

    @Delete
    suspend fun delete(entity: EmployeeEntity): Int
}