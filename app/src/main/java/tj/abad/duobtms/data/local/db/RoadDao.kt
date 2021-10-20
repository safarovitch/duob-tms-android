package tj.abad.duobtms.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import tj.abad.duobtms.data.local.model.RoadEntity

@Dao
interface RoadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(roadEntities: List<RoadEntity>)

    @Query("SELECT * FROM ${RoadEntity.TABLE_NAME} r WHERE r.status=:status ORDER BY r.id")
    fun getAll(status: Boolean = false): List<RoadEntity>

}