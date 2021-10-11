package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.RoadApi
import tj.abad.duobtms.data.remote.model.Cargo
import tj.abad.duobtms.data.remote.model.IncomeCargo
import tj.abad.duobtms.data.remote.model.Road
import tj.abad.duobtms.work.workers.SyncCargoWorker
import tj.abad.duobtms.work.workers.SyncIncomeFromLocalToServerWorker
import java.lang.Exception
import java.util.*

open class RoadRepository(
    private val api: RoadApi,
    private val db: AppDatabase,
    private val dataStoreManager: DataStoreManager,
    private val context: Context
) {

    fun loadCargoIntoRoad(roadId: Long, cargoBarcode: String) {
        runBlocking(Dispatchers.IO) {
            val cargo = db.incomeCargoWithCargosDao().getCargoEntityByBarcode(cargoBarcode)!!
            val userId = runBlocking { dataStoreManager.userId }
            cargo.description += "Пользователь $userId" + if (cargo.roadId != null) "Рейс - ${cargo.roadId};" else "Склад - ${cargo.warehouseId};"
            cargo.warehouseId = null
            cargo.roadId = roadId
            db.cargoDao().insert(cargo)

            val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build()
            val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargoBarcode)
            val workRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                .setConstraints(constraint).setInputData(cargoBarcodeData).build()
            WorkManager.getInstance(context).enqueue(workRequest)
        }
    }

    fun getNewRoads() {
        runBlocking(Dispatchers.IO) {
            val lastPoint = dataStoreManager.roadLastPoint.first()
            val roads = api.getRoads(lastPoint)
            db.roadDao().insert(roads.map { it.toEntity() })
            dataStoreManager.storeValue(longPreferencesKey("road_last_point"), Date().time)
        }
    }

    fun getRoads(): List<Road> {
        return runBlocking(Dispatchers.IO) { db.roadDao().getAll().map { it.toDto() } }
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

    fun getCargoInformationByBarcode(barcode: String, cargoDtos: List<Cargo>? = null): IncomeCargo? {
        val icOrNull = runBlocking(Dispatchers.IO) {db.incomeCargoWithCargosDao().getCargoInformationByBarcode(barcode)}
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
                val cargo = db.incomeCargoWithCargosDao().getCargoEntityByBarcode(barcode)!!.toDto()
                api.updateCargo(cargo)
            }
        } else {
            throw Exception()
        }
    }
}