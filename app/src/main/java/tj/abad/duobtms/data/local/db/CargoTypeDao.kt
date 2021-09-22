package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.CargoTypeEntity
import tj.abad.duobtms.data.local.model.CustomsCodeEntity

@Dao
interface CargoTypeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: CargoTypeEntity): Long

    @Query("SELECT * FROM ${CargoTypeEntity.TABLE_NAME}")
    fun getAll(): Flow<List<CargoTypeEntity>>

    @Query("SELECT * FROM ${CargoTypeEntity.TABLE_NAME} c WHERE c.id=:charId ORDER BY c.name")
    fun getCharacter(charId: Long): Flow<CargoTypeEntity?>

    @Delete
    suspend fun delete(entity: CargoTypeEntity): Int
}