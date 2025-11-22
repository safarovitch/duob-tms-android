package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.CargoEntity
import tj.abad.duobtms.data.local.model.SyncStatus
import tj.abad.duobtms.data.remote.model.CargoStatus

@Dao
interface CargoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CargoEntity): Long

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE deleted = 0")
    fun getAll(): Flow<List<CargoEntity>>

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.id = :id AND c.deleted = 0")
    suspend fun getCargo(id: String): CargoEntity

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.barcode=:barcode AND c.deleted = 0 ORDER BY c.incomeCargoId DESC")
    suspend fun getCargoByBarcode(barcode: String): CargoEntity?

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.roadId = :roadId AND c.deleted = 0 ORDER BY c.id DESC")
    suspend fun getAllCargosByRoadId(roadId: Long): List<CargoEntity>

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} c WHERE c.applicationId = :applicationId AND c.deleted = 0 ORDER BY c.id DESC")
    suspend fun getAllCargosByApplicationId(applicationId: String): List<CargoEntity>

    @Query("DELETE FROM ${CargoEntity.TABLE_NAME} WHERE archived = 1")
    suspend fun deleteArchived()

    @Delete
    suspend fun delete(entity: CargoEntity): Int

    @Update
    suspend fun update(entity: CargoEntity): Int

    @Update
    suspend fun updateAll(entities: List<CargoEntity>): Int

    @Query("UPDATE ${CargoEntity.TABLE_NAME} SET applicationId = :applicationId, status = :status WHERE id IN (:cargoIds)")
    suspend fun updateCargosForApplication(cargoIds: List<String>, applicationId: String, status: CargoStatus): Int

    @Query("UPDATE ${CargoEntity.TABLE_NAME} SET roadId = :roadId, status = :status WHERE id IN (:cargoIds)")
    suspend fun updateCargosForRoad(cargoIds: List<String>, roadId: Long, status: CargoStatus): Int

    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE deleted = 0 AND (syncStatus != :syncedStatus OR syncStatus IS NULL)")
    suspend fun getUnsyncedCargos(syncedStatus: SyncStatus = SyncStatus.SYNCED): List<CargoEntity>
    
    @Query("SELECT * FROM ${CargoEntity.TABLE_NAME} WHERE deleted = 0 AND syncStatus = :syncStatus AND lastSyncAttempt IS NOT NULL AND lastSyncAttempt < :timeThreshold")
    suspend fun getStuckSyncingCargos(syncStatus: SyncStatus, timeThreshold: Long): List<CargoEntity>
    
    @Query("UPDATE ${CargoEntity.TABLE_NAME} SET syncStatus = :newStatus WHERE id IN (:ids)")
    suspend fun updateSyncStatus(ids: List<String>, newStatus: SyncStatus)
}