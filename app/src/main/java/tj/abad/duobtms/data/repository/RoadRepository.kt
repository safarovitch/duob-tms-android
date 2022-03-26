package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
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


    fun loadCargoIntoRoadOrWarehouse(
        roadId: Long? = null,
        warehouseId: Long? = null,
        cargoBarcode: String,
        onError: (message: String) -> Unit
    ) {
        runBlocking(Dispatchers.IO) {
            val cargoStorage = db.cargoStorageDao().getLast()
            if (cargoStorage == null && warehouseId != null) {
                onError("Создайте тариф, для хранения груза!")
                return@runBlocking
            }
            val cargo = db.incomeCargoWithCargosDao().getCargoEntityByBarcode(cargoBarcode)!!
            val userName = runBlocking { dataStoreManager.userName }
            cargo.description += "Пользователь - ${userName.first()}, " + if (cargo.roadId != null) "Рейс - №${cargo.roadId};" else "Склад - ${
                db.warehouseDao().getWarehouseById(cargo.warehouseId ?: 1L).name
            }; \n"
            val warehouse =
                if (warehouseId != null) db.warehouseDao().getWarehouseById(warehouseId) else null
            cargo.warehouseId = warehouseId
            cargo.roadId = roadId
            if (warehouse != null && warehouse.destination) {
                cargo.status = CargoStatus.ARRIVED
                cargo.arrivalDate = LocalDateTime.now()
                cargo.cargoStorageId = cargoStorage?.id
            } else {
                cargo.status = CargoStatus.ONROAD
            }
            db.cargoDao().insert(cargo)

            val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build()
            val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargoBarcode)
            val workRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                .setConstraints(constraint).setInputData(cargoBarcodeData).build()
            WorkManager.getInstance(context).enqueue(workRequest)
        }
    }

    fun loadRoad(roadId: Long) {
        runBlocking(Dispatchers.IO) {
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
    }

    fun syncRoadToServer(roadId: Long) {
        runBlocking(Dispatchers.IO) {
           api.updateRoadStatus(roadId)
        }
    }

    fun getNewRoads() {
        runBlocking(Dispatchers.IO) {
            val lastPoint = dataStoreManager.roadLastPoint.first()
            val roads = api.getRoads(lastPoint)
            db.roadDao().insert(roads.map { it.toEntity() })
            dataStoreManager.storeValue(
                longPreferencesKey("road_last_point"),
                if (roads.isNotEmpty()) roads.last().syncDate else lastPoint
            )
        }
    }

    fun getRoads(isIncomeProcess: Boolean): List<Road> {
        return runBlocking(Dispatchers.IO) { db.roadDao().getAll(status = if (isIncomeProcess) RoadStatus.ARRIVED else RoadStatus.ACTIVE).map { it.toDto() } }
    }

    fun getAllCargosByRoadId(roadId: Long): List<IncomeCargo> {
        val incList = mutableListOf<IncomeCargo>()
        val cargos = runBlocking(Dispatchers.IO) {
            db.cargoDao().getAllCargosByRoadId(roadId)
        }

        cargos.forEach { c ->
            incList.add(getCargoInformationByBarcode(c.barcode, listOf(c.toDto()))!!)
        }
        return incList
    }

    fun getCargoInformationByBarcode(
        barcode: String,
        cargoDtos: List<Cargo>? = null
    ): IncomeCargo? {
        val icOrNull = runBlocking(Dispatchers.IO) {
            db.incomeCargoWithCargosDao().getCargoInformationByBarcode(barcode)
        }
        return if (icOrNull != null) runBlocking(Dispatchers.IO) {
            val ic = icOrNull.toDto()
            ic.clientDto = db.clientDao().getClient(ic.clientId)?.toDto()
            ic.tariffDto = db.tariffDao().getTariffById(ic.tariffId)?.toDto()
            ic.cargoTypeDto = db.cargoTypeDao().getCargoTypeById(ic.cargoTypeId)?.toDto()
            ic.cargoDtos = cargoDtos ?: listOf(db.cargoDao().getCargoByBarcode(barcode)!!.toDto())
            ic
        } else null
    }

    fun syncCargo(barcode: String?) {
        if (barcode != null) {
            runBlocking {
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
            runBlocking {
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

