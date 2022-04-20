package tj.abad.duobtms.data.local.db

import androidx.room.*
import tj.abad.duobtms.data.local.model.ApplicationEntity
import tj.abad.duobtms.data.remote.model.CargoStatus

@Dao
interface ApplicationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(applicationEntities: List<ApplicationEntity>)

    @Query("SELECT * FROM ${ApplicationEntity.TABLE_NAME} WHERE deleted = 0 AND status != :status")
    suspend fun getAll(status: CargoStatus): List<ApplicationEntity>

    @Query("SELECT * FROM ${ApplicationEntity.TABLE_NAME} WHERE id = :applicationId AND deleted = 0")
    suspend fun getById(applicationId: String): ApplicationEntity

    @Query("SELECT * FROM ${ApplicationEntity.TABLE_NAME} WHERE clientId = :clientId AND status == :cargoStatus AND deleted = 0")
    fun getByClientId(
        clientId: Long,
        cargoStatus: CargoStatus = CargoStatus.DRAFT
    ): ApplicationEntity?

    @Query("DELETE FROM ${ApplicationEntity.TABLE_NAME} WHERE archived = 1")
    suspend fun deleteArchived()
}