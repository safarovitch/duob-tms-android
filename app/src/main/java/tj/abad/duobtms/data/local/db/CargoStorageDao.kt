package tj.abad.duobtms.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import tj.abad.duobtms.data.local.model.CargoStorageEntity

@Dao
interface CargoStorageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: CargoStorageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CargoStorageEntity>): List<Long>

    @Query("SELECT * FROM ${CargoStorageEntity.TABLE_NAME}")
    suspend fun getAll(): List<CargoStorageEntity>

    @Query("SELECT * FROM ${CargoStorageEntity.TABLE_NAME} ORDER BY id DESC LIMIT 1")
    suspend fun getLast(): CargoStorageEntity?

    @Query("DELETE FROM ${CargoStorageEntity.TABLE_NAME} WHERE archived = 1")
    suspend fun deleteArchived()
}