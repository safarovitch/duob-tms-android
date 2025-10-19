package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.ClientEntity

@Dao
interface ClientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ClientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ClientEntity>): List<Long>

    @Query("SELECT * FROM ${ClientEntity.TABLE_NAME} WHERE deleted = 0 AND code LIKE '%' || :code || '%' ORDER BY id LIMIT 30")
    suspend fun getAll(code: String): List<ClientEntity>

    @Query("SELECT * FROM ${ClientEntity.TABLE_NAME} t WHERE t.id=:charId AND t.deleted = 0 ORDER BY t.name")
    suspend fun getClient(charId: Long): ClientEntity?

    @Delete
    suspend fun delete(entity: ClientEntity): Int
}