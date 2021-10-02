package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.ProviderEntity
import tj.abad.duobtms.data.local.model.WarehouseEntity

@Dao
interface ProviderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: ProviderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(entities: List<ProviderEntity>): Void

    @Query("SELECT * FROM ${ProviderEntity.TABLE_NAME}")
    fun getAll(): List<ProviderEntity>

    @Query("SELECT * FROM ${ProviderEntity.TABLE_NAME} t WHERE t.id=:charId ORDER BY t.name")
    fun getProvider(charId: Long): Flow<ProviderEntity?>

    @Delete
    suspend fun delete(entity: ProviderEntity): Int
}