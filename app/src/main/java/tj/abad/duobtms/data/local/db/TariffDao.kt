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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(entities: List<TariffEntity>): Void

    @Query("SELECT * FROM ${TariffEntity.TABLE_NAME} WHERE deleted = 0 ")
    fun getAll(): List<TariffEntity>

    @Query("SELECT * FROM ${TariffEntity.TABLE_NAME} t WHERE t.id=:charId AND t.deleted = 0 ORDER BY t.name")
    fun getTariffById(charId: Long): TariffEntity?

    @Delete
    suspend fun delete(entity: TariffEntity): Int
}