package tj.abad.duobtms.data.local.db

import androidx.room.*
import tj.abad.duobtms.data.local.model.WarehouseEntity

@Dao
interface WarehouseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: WarehouseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<WarehouseEntity>): List<Long>

    @Query("SELECT * FROM ${WarehouseEntity.TABLE_NAME} WHERE deleted = 0")
    suspend fun getAll(): List<WarehouseEntity>

    @Query("SELECT t.* FROM ${WarehouseEntity.TABLE_NAME} t WHERE t.id = :id AND t.deleted = 0")
    suspend fun getWarehouseById(id: Long): WarehouseEntity

    @Delete
    suspend fun delete(entity: WarehouseEntity): Int
}