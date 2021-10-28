package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.CargoEntity

@Dao
interface CargoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: CargoEntity): Long

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME}")
    fun getAll(): Flow<List<CargoEntity>>

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.id = :id")
    fun getCargo(id: String): CargoEntity

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.barcode=:barcode ORDER BY c.incomeCargoId DESC")
    fun getCargoByBarcode(barcode: String): CargoEntity?

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.roadId = :roadId ORDER BY c.id DESC")
    fun getAllCargosByRoadId(roadId: Long): List<CargoEntity>

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.applicationId = :applicationId ORDER BY c.id DESC")
    fun getAllCargosByApplicationId(applicationId: String): List<CargoEntity>

    @Delete
    suspend fun delete(entity: CargoEntity): Int
}