package tj.abad.duobtms.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import tj.abad.duobtms.data.local.model.ProductEntity

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(entities: List<ProductEntity>): Void

    @Query("SELECT * FROM ${ProductEntity.TABLE_NAME}")
    fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM ${ProductEntity.TABLE_NAME} t WHERE t.id=:charId ORDER BY t.name")
    fun getProduct(charId: Long): Flow<ProductEntity?>

    @Delete
    suspend fun delete(entity: ProductEntity): Int
}