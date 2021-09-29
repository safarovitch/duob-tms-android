package tj.abad.duobtms.data.mapper

import tj.abad.duobtms.data.local.model.WarehouseEntity
import tj.abad.duobtms.data.remote.model.Warehouse

fun WarehouseEntity.toWarehouse() = Warehouse(
    id = id,
    name = name,
    updatedDate = updatedDate,
    createdDate = createdDate
)

//fun Warehouse.toWarehouseEntity() = WarehouseEntity(
//    id = id,
//    name = name,
//    createdDate = createdDate,
//    updatedDate = updatedDate
//)