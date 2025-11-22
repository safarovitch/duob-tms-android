package tj.abad.duobtms.data.local.db

import androidx.room.*
import tj.abad.duobtms.data.local.model.ApplicationEntity
import tj.abad.duobtms.data.local.model.ApplicationWithClient
import tj.abad.duobtms.data.local.model.SyncStatus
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
    suspend fun getByClientId(
        clientId: Long,
        cargoStatus: CargoStatus = CargoStatus.DRAFT
    ): ApplicationEntity?

    @Query("DELETE FROM ${ApplicationEntity.TABLE_NAME} WHERE archived = 1")
    suspend fun deleteArchived()

    @Query("""
        SELECT a.*, c.name as clientName, c.username as clientUsername, c.code as clientCode, 
               c.phoneNumber as clientPhoneNumber, c.address as clientAddress, 
               c.amount as clientAmount, c.balance as clientBalance
        FROM ${ApplicationEntity.TABLE_NAME} a 
        LEFT JOIN ${tj.abad.duobtms.data.local.model.ClientEntity.TABLE_NAME} c ON a.clientId = c.id 
        WHERE a.deleted = 0 AND a.status != :status
    """)
    suspend fun getAllWithClients(status: CargoStatus): List<ApplicationWithClient>

    @Query("SELECT * FROM ${ApplicationEntity.TABLE_NAME} WHERE deleted = 0 AND (syncStatus != :syncedStatus OR syncStatus IS NULL)")
    suspend fun getUnsyncedApplications(syncedStatus: SyncStatus = SyncStatus.SYNCED): List<ApplicationEntity>
    
    @Query("SELECT * FROM ${ApplicationEntity.TABLE_NAME} WHERE deleted = 0 AND syncStatus = :syncStatus AND lastSyncAttempt IS NOT NULL AND lastSyncAttempt < :timeThreshold")
    suspend fun getStuckSyncingApplications(syncStatus: SyncStatus, timeThreshold: Long): List<ApplicationEntity>
    
    @Query("UPDATE ${ApplicationEntity.TABLE_NAME} SET syncStatus = :newStatus WHERE id IN (:ids)")
    suspend fun updateSyncStatus(ids: List<String>, newStatus: SyncStatus)
}