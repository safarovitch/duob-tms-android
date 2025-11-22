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
    suspend fun insertAll(entities: List<ProviderEntity>): List<Long>

    @Query("SELECT * FROM ${ProviderEntity.TABLE_NAME} WHERE deleted = 0 AND (code LIKE '%' || :code || '%' OR COALESCE(name, '') LIKE '%' || :code || '%') ORDER BY id LIMIT 30")
    suspend fun getAll(code: String): List<ProviderEntity>

    @Query("SELECT * FROM ${ProviderEntity.TABLE_NAME} WHERE deleted = 0 ORDER BY id LIMIT 30")
    suspend fun getAll(): List<ProviderEntity>

    @Query("SELECT COUNT(*) FROM ${ProviderEntity.TABLE_NAME} WHERE deleted = 0")
    suspend fun getCount(): Int

    @Query("SELECT * FROM ${ProviderEntity.TABLE_NAME} t WHERE t.id=:charId AND t.deleted = 0 ORDER BY t.name")
    suspend fun getProvider(charId: Long): ProviderEntity?

    @Delete
    suspend fun delete(entity: ProviderEntity): Int
}