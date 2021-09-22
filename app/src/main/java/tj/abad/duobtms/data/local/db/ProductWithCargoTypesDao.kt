package tj.abad.duobtms.data.local.db

import androidx.room.*
import tj.abad.duobtms.data.local.model.ProductEntity
import tj.abad.duobtms.data.local.model.ProductWithCargoTypes
import tj.abad.duobtms.data.local.model.ProviderEntity

@Dao
interface ProductWithCargoTypesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: ProviderEntity): Long

    @Transaction
    @Query("SELECT * FROM ${ProductEntity.TABLE_NAME}")
    fun getProductWithCargoTypes(): List<ProductWithCargoTypes>
}