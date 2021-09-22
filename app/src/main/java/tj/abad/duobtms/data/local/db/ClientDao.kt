package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.ClientEntity

@Dao
interface ClientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: ClientEntity): Long

    @Query("SELECT * FROM ${ClientEntity.TABLE_NAME}")
    fun getAll(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM ${ClientEntity.TABLE_NAME} t WHERE t.id=:charId ORDER BY t.name")
    fun getProvider(charId: Long): Flow<ClientEntity?>

    @Delete
    suspend fun delete(entity: ClientEntity): Int
}