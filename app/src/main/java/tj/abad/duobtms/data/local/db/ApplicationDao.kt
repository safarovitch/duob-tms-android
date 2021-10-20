package tj.abad.duobtms.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import tj.abad.duobtms.data.local.model.ApplicationEntity
import tj.abad.duobtms.data.local.model.RoadEntity

@Dao
interface ApplicationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(applicationEntities: List<ApplicationEntity>)

    @Query("SELECT * FROM ${ApplicationEntity.TABLE_NAME}")
    fun getAll(): List<ApplicationEntity>

    @Query("SELECT * FROM ${ApplicationEntity.TABLE_NAME} WHERE id = :applicationId")
    fun getById(applicationId: String): ApplicationEntity
}