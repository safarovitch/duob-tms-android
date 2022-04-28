package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_LOADING
import tj.abad.duobtms.data.remote.api.RoadApi
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.CargoStatus
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.remote.model.Road
import tj.abad.duobtms.work.workers.SyncCargoWorker
import tj.abad.duobtms.work.workers.SyncRoadToServerWorker
import java.time.LocalDateTime

open class RoadRepository(
    private val api: RoadApi,
    private val db: AppDatabase,
    private val dataStoreManager: DataStoreManager,
    private val context: Context
) {


    suspend fun loadCargoIntoRoadOrWarehouse(
        roadId: Long? = null,
        warehouseId: Long? = null,
        cargoBarcode: String,
        onError: (message: String) -> Unit,
        onSuccess: () -> Unit
    ) {
        dataStoreManager.storeValue(IS_LOADING, true)
        val cargoStorage = db.cargoStorageDao().getLast()
        if (cargoStorage == null && warehouseId != null) {
            dataStoreManager.storeValue(IS_LOADING, false)
            onError("Создайте тариф, для хранения груза!")
            return
        }
        val cargo = db.incomeCargoWithCargosDao().getCargoEntityByBarcode(cargoBarcode)!!
        if (cargo.status == CargoStatus.ONROAD || cargo.status == CargoStatus.FORMALIZED) {
            val userName = dataStoreManager.userName.first()
            val warehouse =
                if (warehouseId != null) db.warehouseDao().getWarehouseById(warehouseId) else null
            cargo.warehouseId = warehouseId
            cargo.roadId = roadId
            if (warehouse != null && warehouse.destination) {
                cargo.status = CargoStatus.ARRIVED
                cargo.arrivalDate = LocalDateTime.now()
                cargo.cargoStorageId = cargoStorage?.id
                cargo.description += "Пользователь - ${userName}, " + if (cargo.roadId != null) "Рейс - №${cargo.roadId};" else "Склад - ${
                    db.warehouseDao().getWarehouseById(cargo.warehouseId ?: 1L).name
                }; \n"
            } else {
                cargo.status = CargoStatus.ONROAD
                cargo.description += "Пользователь - ${userName}, " + if (cargo.roadId != null) "Рейс - №${cargo.roadId};" else "Склад - ${
                    db.warehouseDao().getWarehouseById(cargo.warehouseId ?: 1L).name
                }; \n"
            }
            db.cargoDao().insert(cargo)

            val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build()
            val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargoBarcode)
            val workRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                .setConstraints(constraint).setInputData(cargoBarcodeData).build()
            WorkManager.getInstance(context).enqueue(workRequest)
            onSuccess()
        } else {
            onError("AAA HELP!!!")
            onError("Такого груза нет!")
        }
        dataStoreManager.storeValue(IS_LOADING, false)
    }

    suspend fun loadRoad(roadId: Long) {
        val road = db.roadDao().getById(roadId)
        road.status = RoadStatus.LOADED
        db.roadDao().insert(listOf(road))
        val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true).build()
        val synRoadId = workDataOf("id" to roadId)
        val workRequest = OneTimeWorkRequestBuilder<SyncRoadToServerWorker>()
            .setConstraints(constraint).setInputData(synRoadId).build()
        WorkManager.getInstance(context).enqueue(workRequest)
    }

    fun syncRoadToServer(roadId: Long) {
        runBlocking(Dispatchers.IO) {
            api.updateRoadStatus(roadId)
        }
    }

    fun getNewRoads() {
        runBlocking(Dispatchers.IO) {
            dataStoreManager.storeValue(IS_LOADING, true)
            val lastPoint = dataStoreManager.roadLastPoint.first()
            val roads = api.getRoads(lastPoint)
            db.roadDao().insert(roads.map { it.toEntity() })
            dataStoreManager.storeValue(
                longPreferencesKey("road_last_point"),
                if (roads.isNotEmpty()) roads.last().syncDate else lastPoint
            )
            dataStoreManager.storeValue(IS_LOADING, false)
        }
        runBlocking(Dispatchers.IO) {
            db.roadDao().deleteArchived()
        }
    }

    suspend fun getRoads(isIncomeProcess: Boolean): List<Road> {
        return db.roadDao()
            .getAll(status = if (isIncomeProcess) RoadStatus.ARRIVED else RoadStatus.ACTIVE)
            .map { it.toDto() }
    }

    suspend fun getAllCargosByRoadId(roadId: Long): List<IncomeCargo> {
//        dataStoreManager.storeValue(IS_LOADING, true)
        val incList = mutableListOf<IncomeCargo>()
        val cargos = db.cargoDao().getAllCargosByRoadId(roadId)
        cargos.forEach { c ->
            incList.add(getCargoInformationByBarcode(c.barcode, listOf(c.toDto()))!!)
        }
//        dataStoreManager.storeValue(IS_LOADING, false)
        return incList
    }

    suspend fun getCargoInformationByBarcode(
        barcode: String,
        cargoDtos: List<Cargo>? = null
    ): IncomeCargo? {
        val icOrNull = db.incomeCargoWithCargosDao().getCargoInformationByBarcode(barcode)
        return if (icOrNull != null) {
            val ic = icOrNull.toDto()
//            ic.clientDto = db.clientDao().getClient(ic.clientId)?.toDto()
//            ic.tariffDto = db.tariffDao().getTariffById(ic.tariffId)?.toDto()
//            ic.cargoTypeDto = db.cargoTypeDao().getCargoTypeById(ic.cargoTypeId)?.toDto()
            ic.cargoDtos = cargoDtos ?: listOf(db.cargoDao().getCargoByBarcode(barcode)!!.toDto())
            ic
        } else null
    }

    fun syncCargo(barcode: String?) {
        if (barcode != null) {
            runBlocking(Dispatchers.IO) {
                val cargo =
                    db.incomeCargoWithCargosDao().getCargoEntityByBarcodeForSync(barcode)!!.toDto()
                api.updateCargo(cargo)
            }
        } else {
            throw Exception()
        }
    }

    fun syncIncomeCargo(incomeCargoId: String?) {
        if (incomeCargoId != null) {
            runBlocking(Dispatchers.IO) {
                val incomeCargo =
                    db.incomeCargoWithCargosDao().getIncomeCargoEntityByUUIDForSync(incomeCargoId)
                        .toDto()
                api.updateIncomeCargo(incomeCargo)
            }
        } else {
            throw Exception()
        }
    }
}


enum class RoadStatus(val value: String, val description: String) {
    ARRIVED("arrived", "Рейс прибыл в склад назначение"),
    ACTIVE("active", "Рейс активен"),
    COMPLETED("completed", "Рейс завершен"),
    LOADED("loaded", "Рейс загружен")
}

