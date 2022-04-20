package tj.abad.duobtms.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import tj.abad.duobtms.data.local.model.RoadEntity
import tj.abad.duobtms.data.repository.RoadStatus

@Dao
interface RoadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(roadEntities: List<RoadEntity>)

    @Query("SELECT * FROM ${RoadEntity.TABLE_NAME} r WHERE r.status = :status AND r.deleted = 0 ORDER BY r.id")
    suspend fun getAll(status: RoadStatus = RoadStatus.ACTIVE): List<RoadEntity>

    @Query("SELECT * FROM ${RoadEntity.TABLE_NAME} r WHERE r.id = :roadId")
    suspend fun getById(roadId: Long): RoadEntity

    @Query("DELETE FROM ${RoadEntity.TABLE_NAME} WHERE archived = 1")
    suspend fun deleteArchived()

}