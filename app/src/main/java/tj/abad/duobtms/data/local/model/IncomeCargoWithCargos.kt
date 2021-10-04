package tj.abad.duobtms.data.local.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Relation

data class IncomeCargoWithCargos(
    @Embedded
    val incomeCargoEntity: IncomeCargoEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "incomeCargoId"
    )
    val cargo: List<CargoEntity>
)