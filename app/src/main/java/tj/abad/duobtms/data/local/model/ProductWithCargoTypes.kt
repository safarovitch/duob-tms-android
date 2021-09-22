package tj.abad.duobtms.data.local.model

import androidx.room.Embedded
import androidx.room.Relation

data class ProductWithCargoTypes(
    @Embedded
    val productEntity: ProductEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val cargoTypes: List<CargoTypeEntity>
)