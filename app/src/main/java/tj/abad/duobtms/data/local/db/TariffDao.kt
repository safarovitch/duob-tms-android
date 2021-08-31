package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.ProviderEntity
import tj.abad.duobtms.data.local.model.TariffEntity
import tj.abad.duobtms.data.local.model.WarehouseEntity

@Dao
interface TariffDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: TariffEntity): Long

    @Query("SELECT * FROM ${TariffEntity.TABLE_NAME}")
    fun getAll(): Flow<List<WarehouseEntity>>

    @Query("SELECT * FROM ${TariffEntity.TABLE_NAME} t WHERE t.id=:charId ORDER BY t.name")
    fun getProvider(charId: Long): Flow<TariffEntity?>

    @Delete
    suspend fun delete(entity: TariffEntity): Int
}