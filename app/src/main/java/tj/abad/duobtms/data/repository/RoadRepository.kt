package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.work.*
import kotlinx.coroutines.flow.first
import tj.abad.duobtms.data.cache.CacheManager
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.model.SyncStatus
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
    private val context: Context,
    private val cacheManager: CacheManager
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

            // Invalidate cache for this road if cargo was loaded into a road
            if (roadId != null) {
                invalidateCargosCache(roadId)
            }

            val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build()
            val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargoBarcode)
            val workRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                .setConstraints(constraint)
                .setInputData(cargoBarcodeData)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueue(workRequest)
            onSuccess()
        } else {
            onError("Такого груза нет!")
        }
        dataStoreManager.storeValue(IS_LOADING, false)
    }

    suspend fun loadRoad(roadId: Long, onSuccess: () -> Unit) {
        val road = db.roadDao().getById(roadId)
        road.status = RoadStatus.LOADED
        db.roadDao().insert(listOf(road))
        val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true).build()
        val synRoadId = workDataOf("id" to roadId)
        val workRequest = OneTimeWorkRequestBuilder<SyncRoadToServerWorker>()
            .setConstraints(constraint)
            .setInputData(synRoadId)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueue(workRequest)
        onSuccess()
    }

    suspend fun syncRoadToServer(roadId: Long) {
        api.updateRoadStatus(roadId)
    }

    suspend fun getNewRoads() {
        dataStoreManager.storeValue(IS_LOADING, true)
        val lastPoint = dataStoreManager.roadLastPoint.first()
        val roads = api.getRoads(lastPoint)
        db.roadDao().insert(roads.map { it.toEntity() })
        dataStoreManager.storeValue(
            longPreferencesKey("road_last_point"),
            if (roads.isNotEmpty()) roads.last().syncDate else lastPoint
        )
        dataStoreManager.storeValue(IS_LOADING, false)
        db.roadDao().deleteArchived()
    }

    suspend fun getRoads(isIncomeProcess: Boolean): List<Road> {
        return db.roadDao()
            .getAll(status = if (isIncomeProcess) RoadStatus.ARRIVED else RoadStatus.ACTIVE)
            .map { it.toDto() }
    }

    suspend fun getAllCargosByRoadId(roadId: Long): List<IncomeCargo> {
        dataStoreManager.storeValue(IS_LOADING, true)
        
        // Check cache first
        val cacheKey = "cargos_road_$roadId"
        val cachedCargos = cacheManager.listCache[cacheKey] as? List<IncomeCargo>
        if (cachedCargos != null) {
            dataStoreManager.storeValue(IS_LOADING, false)
            return cachedCargos
        }
        
        // If not in cache, fetch from database
        val incomesCargos = db.incomeCargoWithCargosDao().getCargosByRoadIdWithIncomeCargoAndClient(roadId)
            .map { it.toIncomeCargo() }
        
        // Cache the results
        cacheManager.listCache[cacheKey] = incomesCargos
        
        dataStoreManager.storeValue(IS_LOADING, false)
        return incomesCargos
    }

    suspend fun invalidateCargosCache(roadId: Long) {
        val cacheKey = "cargos_road_$roadId"
        cacheManager.listCache.remove(cacheKey)
    }

    suspend fun updateCargosForRoad(cargoIds: List<String>, roadId: Long, status: CargoStatus) {
        db.cargoDao().updateCargosForRoad(cargoIds, roadId, status)
    }

    suspend fun getCargoInformationByBarcode(
        barcode: String,
        cargoDtos: List<Cargo>? = null
    ): IncomeCargo? {
        val icOrNull = db.incomeCargoWithCargosDao().getCargoInformationByBarcode(barcode)
        return if (icOrNull != null) {
            val ic = icOrNull.toDto()
            if (cargoDtos != null) {
                ic.cargoDtos = cargoDtos
            } else {
                val cargoEntity = db.cargoDao().getCargoByBarcode(barcode)
                if (cargoEntity != null) {
                    ic.cargoDtos = listOf(cargoEntity.toDto())
                } else {
                    ic.cargoDtos = listOf()
                }
            }
            ic
        } else null
    }

    suspend fun syncCargo(barcode: String?) {
        if (barcode != null) {
            val cargoEntity = db.incomeCargoWithCargosDao().getCargoEntityByBarcodeForSync(barcode)
            if (cargoEntity != null) {
                val cargo = cargoEntity.toDto()
                
                // Mark as syncing
                cargoEntity.syncStatus = SyncStatus.SYNCING
                cargoEntity.lastSyncAttempt = System.currentTimeMillis()
                db.cargoDao().insert(cargoEntity)
                
                try {
                    api.updateCargo(cargo)
                    
                    // Mark as synced on success
                    cargoEntity.syncStatus = SyncStatus.SYNCED
                    cargoEntity.lastSyncAttempt = System.currentTimeMillis()
                    db.cargoDao().insert(cargoEntity)
                } catch (e: Exception) {
                    // Mark as failed on error
                    cargoEntity.syncStatus = SyncStatus.FAILED
                    cargoEntity.lastSyncAttempt = System.currentTimeMillis()
                    db.cargoDao().insert(cargoEntity)
                    throw e
                }
            } else {
                throw Exception("Cargo not found for barcode: $barcode")
            }
        } else {
            throw Exception("Cargo barcode is null")
        }
    }

    suspend fun getUnsyncedCargos(): List<tj.abad.duobtms.data.local.model.CargoEntity> {
        // First, recover any stuck SYNCING items (older than 5 minutes)
        recoverStuckSyncingCargos()
        return db.cargoDao().getUnsyncedCargos()
    }
    
    private suspend fun recoverStuckSyncingCargos() {
        val fiveMinutesAgo = System.currentTimeMillis() - (5 * 60 * 1000) // 5 minutes in milliseconds
        val stuckCargos = db.cargoDao().getStuckSyncingCargos(
            SyncStatus.SYNCING,
            fiveMinutesAgo
        )
        
        if (stuckCargos.isNotEmpty()) {
            val ids = stuckCargos.map { it.id }
            db.cargoDao().updateSyncStatus(ids, SyncStatus.NOT_SYNCED)
        }
    }

    suspend fun syncIncomeCargo(incomeCargoId: String?) {
        if (incomeCargoId != null) {
            val incomeCargoEntity =
                db.incomeCargoWithCargosDao().getIncomeCargoEntityByUUIDForSync(incomeCargoId)
            if (incomeCargoEntity != null) {
                val incomeCargo = incomeCargoEntity.toDto()
                
                // Mark as syncing
                incomeCargoEntity.syncStatus = SyncStatus.SYNCING
                incomeCargoEntity.lastSyncAttempt = System.currentTimeMillis()
                db.incomeCargoWithCargosDao().insert(incomeCargoEntity)
                
                try {
                    api.updateIncomeCargo(incomeCargo)
                    
                    // Mark as synced on success
                    incomeCargoEntity.syncStatus = SyncStatus.SYNCED
                    incomeCargoEntity.lastSyncAttempt = System.currentTimeMillis()
                    db.incomeCargoWithCargosDao().insert(incomeCargoEntity)
                } catch (e: Exception) {
                    // Mark as failed on error
                    incomeCargoEntity.syncStatus = SyncStatus.FAILED
                    incomeCargoEntity.lastSyncAttempt = System.currentTimeMillis()
                    db.incomeCargoWithCargosDao().insert(incomeCargoEntity)
                    throw e
                }
            } else {
                throw Exception("Income cargo not found for UUID: $incomeCargoId")
            }
        } else {
            throw Exception("Income cargo ID is null")
        }
    }
}


enum class RoadStatus(val value: String, val description: String) {
    ARRIVED("arrived", "Рейс прибыл в склад назначение"),
    ACTIVE("active", "Рейс активен"),
    COMPLETED("completed", "Рейс завершен"),
    LOADED("loaded", "Рейс загружен")
}

