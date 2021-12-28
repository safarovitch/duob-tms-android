package tj.abad.duobtms.data.remote.model

import tj.abad.duobtms.data.local.model.CargoStorageEntity

class CargoStorage(
    val id: Long,
    val freeTime: Int,
    val price: Double,
    val syncDate: Long = 0L
) {
    fun toEntity(): CargoStorageEntity {
        return CargoStorageEntity(id,freeTime,price)
    }
}