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
    fun insert(roadEntities: List<RoadEntity>)

    @Query("SELECT * FROM ${RoadEntity.TABLE_NAME} r WHERE r.status = :status AND r.deleted = 0 ORDER BY r.id")
    fun getAll(status: RoadStatus = RoadStatus.ACTIVE): List<RoadEntity>

    @Query("SELECT * FROM ${RoadEntity.TABLE_NAME} r WHERE r.id = :roadId")
    fun getById(roadId: Long): RoadEntity

}