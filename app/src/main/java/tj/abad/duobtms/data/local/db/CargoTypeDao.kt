package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.CargoTypeEntity
import tj.abad.duobtms.data.local.model.CustomsCodeEntity

@Dao
interface CargoTypeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: CargoTypeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CargoTypeEntity>): List<Long>

    @Query("SELECT * FROM ${CargoTypeEntity.TABLE_NAME} WHERE deleted = 0")
    suspend fun getAll(): List<CargoTypeEntity>

    @Query("SELECT * FROM ${CargoTypeEntity.TABLE_NAME} c WHERE c.id=:charId AND c.deleted = 0 ORDER BY c.name")
    suspend fun getCargoTypeById(charId: Long): CargoTypeEntity?

    @Delete
    suspend fun delete(entity: CargoTypeEntity): Int
}