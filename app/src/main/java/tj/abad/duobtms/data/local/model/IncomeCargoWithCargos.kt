package tj.abad.duobtms.data.local.model

import androidx.room.Embedded
import androidx.room.Relation

data class IncomeCargoWithCargos(
    @Embedded
    val incomeCargoEntity: IncomeCargoEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "incomeCargoId"
    )
    val cargoTypes: List<CargoEntity>
)