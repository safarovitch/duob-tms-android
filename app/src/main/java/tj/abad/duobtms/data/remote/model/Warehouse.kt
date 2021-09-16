package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.ui.income.survey.BaseSingleChoiceType
import java.time.LocalDateTime
import java.util.*

data class Warehouse(
    val id: Long,
    val name: String,
    val updatedDate: String,
    val createdDate: String
)

data class WarehouseObj(
    val content: List<Warehouse>
)
