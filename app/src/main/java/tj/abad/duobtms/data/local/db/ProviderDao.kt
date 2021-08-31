package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.ProviderEntity
import tj.abad.duobtms.data.local.model.WarehouseEntity

@Dao
interface ProviderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: ProviderEntity): Long

    @Query("SELECT * FROM ${ProviderEntity.TABLE_NAME}")
    fun getAll(): Flow<List<WarehouseEntity>>

    @Query("SELECT * FROM ${ProviderEntity.TABLE_NAME} t WHERE t.id=:charId ORDER BY t.name")
    fun getProvider(charId: Long): Flow<WarehouseEntity?>

    @Delete
    suspend fun delete(entity: ProviderEntity): Int
}