package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.CargoEntity
import tj.abad.duobtms.data.local.model.CargoTypeEntity

@Dao
interface CargoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: CargoEntity): Long

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME}")
    fun getAll(): Flow<List<CargoEntity>>

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.id=:id ORDER BY c.incomeCargoId DESC")
    fun getCargo(id: Long): Flow<CargoEntity?>

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.roadId = :roadId ORDER BY c.id DESC")
    fun getAllCargosByRoadId(roadId: Long): List<CargoEntity>

    @Delete
    suspend fun delete(entity: CargoEntity): Int
}