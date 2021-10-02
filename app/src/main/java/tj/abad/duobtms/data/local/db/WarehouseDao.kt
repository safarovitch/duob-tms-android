package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.WarehouseEntity
import tj.abad.duobtms.data.remote.model.Warehouse

@Dao
interface WarehouseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: WarehouseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(entities: List<WarehouseEntity>): Void

    @Query("SELECT * FROM ${WarehouseEntity.TABLE_NAME}")
    fun getAll(): List<WarehouseEntity>

    @Query("SELECT * FROM ${WarehouseEntity.TABLE_NAME} t WHERE t.id=:charId ORDER BY t.name")
    fun getWarehouse(charId: Long): Flow<WarehouseEntity?>

    @Delete
    suspend fun delete(entity: WarehouseEntity): Int
}