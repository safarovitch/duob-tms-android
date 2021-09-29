package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.ClientEntity

@Dao
interface ClientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: ClientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(entities: List<ClientEntity>): Void

    @Query("SELECT * FROM ${ClientEntity.TABLE_NAME}")
    fun getAll(): List<ClientEntity>

    @Query("SELECT * FROM ${ClientEntity.TABLE_NAME} t WHERE t.id=:charId ORDER BY t.name")
    fun getClient(charId: Long): ClientEntity?

    @Delete
    suspend fun delete(entity: ClientEntity): Int
}