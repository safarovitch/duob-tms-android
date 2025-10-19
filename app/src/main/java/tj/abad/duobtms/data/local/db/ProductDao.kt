package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.ProductEntity

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ProductEntity>): List<Long>

    @Query("SELECT * FROM ${ProductEntity.TABLE_NAME} WHERE deleted = 0 AND name LIKE '%' || :title || '%' ORDER BY id")
    suspend fun getAll(title: String): List<ProductEntity>

    @Query("SELECT * FROM ${ProductEntity.TABLE_NAME} t WHERE t.id=:charId AND t.deleted = 0 ORDER BY t.name")
    fun getProduct(charId: Long): Flow<ProductEntity?>

    @Delete
    suspend fun delete(entity: ProductEntity): Int
}