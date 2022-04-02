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
import tj.abad.duobtms.data.remote.api.ApplicationApi
import tj.abad.duobtms.data.remote.model.*
import tj.abad.duobtms.work.workers.ApplicationSyncToServerWorker
import tj.abad.duobtms.work.workers.SyncCargoWorker
import java.time.LocalDateTime
import java.util.*

open class ApplicationRepository(
    private val api: ApplicationApi,
    private val db: AppDatabase,
    private val dataStoreManager: DataStoreManager,
    private val context: Context
) {

    fun getNewApplications() {
        runBlocking(Dispatchers.IO) {
            dataStoreManager.storeValue(IS_LOADING, true)
            val lastPoint = dataStoreManager.applicationLastPoint.first()
            val applications = api.getApplications(lastPoint, dataStoreManager.warehouseId.first())
            db.applicationDao().insert(applications.map { it.toEntity() })
            dataStoreManager.storeValue(
                longPreferencesKey("application_last_point"),
                if (applications.isNotEmpty()) applications.last().syncDate else lastPoint
            )
            dataStoreManager.storeValue(IS_LOADING, false)
        }
    }

    suspend fun getApplications(): List<Application> {
        dataStoreManager.storeValue(IS_LOADING, true)
        return db.applicationDao().getAll(CargoStatus.ISSUED).map { it.toDto() }
            .map { v ->
                v.clientDto = db.clientDao().getClient(v.clientId)?.toDto()
                v
            }
    }

    fun getApplicationById(applicationId: String): Application {
        return runBlocking(Dispatchers.IO) {
            db.applicationDao().getById(applicationId).toDto()
        }
    }

    suspend fun getAllCargoStorages(): List<CargoStorage> {
        return db.cargoStorageDao().getAll().map { it.toDto() }
    }

    fun getApplicationByClientId(clientId: Long): Application? {
        return runBlocking(Dispatchers.IO) {
            db.applicationDao().getByClientId(clientId)?.toDto()
        }
    }

    fun getApplicationCargos(applicationId: String): List<IncomeCargo> {
        val incomesCargos = mutableListOf<IncomeCargo>()
        runBlocking(Dispatchers.IO) {
            dataStoreManager.storeValue(IS_LOADING, true)
            val cargos = db.cargoDao().getAllCargosByApplicationId(applicationId)
            cargos.forEach { c ->
                incomesCargos.add(getCargoInformationByBarcode(c.barcode, listOf(c.toDto()))!!)
            }
            dataStoreManager.storeValue(IS_LOADING, false)
        }
        return incomesCargos
    }

    fun getClients(search: String): List<Client> {
        return runBlocking(Dispatchers.IO) { db.clientDao().getAll("%$search%").map { it.toDto() } }
    }

    suspend fun getClientById(clientId: Long): Client? {
        return db.clientDao().getClient(clientId)?.toDto()
    }

    fun getCargoByBarcode(barcode: String): Cargo? {
        return runBlocking(Dispatchers.IO) { db.cargoDao().getCargoByBarcode(barcode)?.toDto() }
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
//            ic.tariffDto = db.tariffDao().getTariffById(ic.tariffId)?.toDto()
//            ic.cargoTypeDto = db.cargoTypeDao().getCargoTypeById(ic.cargoTypeId)?.toDto()
            ic.cargoDtos = cargoDtos ?: listOf(db.cargoDao().getCargoByBarcode(barcode)!!.toDto())
            ic
        } else null
    }

    fun createApplication(
        cargoIds: List<String>,
        clientId: Long,
        amount: Double,
        numberVehicle: String
    ) {
        runBlocking(Dispatchers.IO) {
            val userId = dataStoreManager.userId.first()
            val application = Application(
                id = UUID.randomUUID().toString(),
                deleted = false,
                clientId = clientId,
                amount = amount,
                status = CargoStatus.WAITING,
                createdById = userId,
                numberVehicle = numberVehicle
            ).toEntity()
            db.applicationDao().insert(listOf(application))

            val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build()
            val applicationId =
                workDataOf("APPLICATION_ID" to application.id, "IS_UPDATING" to false)
            val workRequest = OneTimeWorkRequestBuilder<ApplicationSyncToServerWorker>()
                .setConstraints(constraint).setInputData(applicationId).build()
            val cargoWorkRequestList = mutableListOf<OneTimeWorkRequest>()

            cargoIds.forEach {
                val cargo = db.cargoDao().getCargo(it)
                cargo.applicationId = application.id
                db.cargoDao().insert(cargo)
                val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargo.barcode)
                val cargoWorkRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                    .setConstraints(constraint).setInputData(cargoBarcodeData).build()
                cargoWorkRequestList.add(cargoWorkRequest)
            }
            WorkManager.getInstance(context).beginWith(workRequest).then(cargoWorkRequestList)
                .enqueue()
        }
    }

    fun createDraftApplication(
        cargoIds: List<String>,
        clientId: Long,
        amount: Double,
        numberVehicle: String?
    ) {
        runBlocking(Dispatchers.IO) {
            val userId = dataStoreManager.userId.first()
            val application = Application(
                id = UUID.randomUUID().toString(),
                deleted = false,
                clientId = clientId,
                amount = amount,
                status = CargoStatus.DRAFT,
                createdById = userId,
                numberVehicle = numberVehicle
            ).toEntity()
            db.applicationDao().insert(listOf(application))

            cargoIds.forEach {
                val cargo = db.cargoDao().getCargo(it)
                cargo.applicationId = application.id
                db.cargoDao().insert(cargo)
            }
        }
    }

    suspend fun changeDraftApplication(
        applicationId: String,
        cargoIds: List<String>,
        amount: Double,
        numberVehicle: String?
    ) {
            val application = db.applicationDao().getById(applicationId)
            application.amount = amount
            application.numberVehicle = numberVehicle
            db.applicationDao().insert(listOf(application))
            val applicationCargos = db.cargoDao().getAllCargosByApplicationId(applicationId)
            val deleted = applicationCargos.filter { !cargoIds.contains(it.id) }
            deleted.forEach {
                it.applicationId = null
            }
            db.incomeCargoWithCargosDao().insertAllCargos(deleted)
            cargoIds.forEach {
                val cargo = db.cargoDao().getCargo(it)
                cargo.applicationId = applicationId
                db.cargoDao().insert(cargo)
            }
    }

    fun syncApplication(applicationId: String?, isUpdating: Boolean) {
        if (applicationId != null) {
            runBlocking(Dispatchers.IO) {
                val application = db.applicationDao().getById(applicationId = applicationId).toDto()
                if (isUpdating) {
                    api.updateApplication(application)
                } else {
                    api.postApplication(application)
                }
            }
        } else {
            throw Exception()
        }
    }

    suspend fun changeApplicationStatus(applicationId: String, onSuccess: () -> Unit) {
        val constraint =
            Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build()
        val application = db.applicationDao().getById(applicationId)
        val cargoWorkRequestList = mutableListOf<OneTimeWorkRequest>()
        if (application.status == CargoStatus.PAID) {
            dataStoreManager.storeValue(IS_LOADING, true)
            application.status = CargoStatus.ISSUED
            db.cargoDao().getAllCargosByApplicationId(applicationId).forEach { cargo ->
                cargo.status = CargoStatus.ISSUED
                val userName = dataStoreManager.userName.first()
                cargo.description =
                    "Пользователь - ${userName.first()}, " + if (cargo.roadId != null) "Рейс - №${cargo.roadId};" else "Склад - ${
                        db.warehouseDao().getWarehouseById(cargo.warehouseId ?: 1L).name
                    }; \n"
                cargo.roadId = null
                cargo.warehouseId = null
                cargo.dateOfIssue = LocalDateTime.now()
                db.cargoDao().insert(cargo)

                val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargo.barcode)
                val workRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                    .setConstraints(constraint).setInputData(cargoBarcodeData).build()
                cargoWorkRequestList.add(workRequest)
            }
        }
        db.applicationDao().insert(listOf(application))
        val applicationIdData =
            workDataOf("APPLICATION_ID" to application.id, "IS_UPDATING" to true)
        val workRequest = OneTimeWorkRequestBuilder<ApplicationSyncToServerWorker>()
            .setConstraints(constraint).setInputData(applicationIdData).build()
        WorkManager.getInstance(context).beginWith(workRequest).then(cargoWorkRequestList)
            .enqueue()
        dataStoreManager.storeValue(IS_LOADING, false)
        onSuccess()
    }

    suspend fun sendDraftApplication(
        applicationId: String,
        cargoIds: List<String>,
        amount: Double,
        numberVehicle: String
    ) {
            val application = db.applicationDao().getById(applicationId)
            application.status = CargoStatus.WAITING
            application.amount = amount
            application.numberVehicle = numberVehicle
            db.applicationDao().insert(listOf(application))
            val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build()
            val applicationData =
                workDataOf("APPLICATION_ID" to applicationId, "IS_UPDATING" to false)
            val workRequest = OneTimeWorkRequestBuilder<ApplicationSyncToServerWorker>()
                .setConstraints(constraint).setInputData(applicationData).build()
            val cargoWorkRequestList = mutableListOf<OneTimeWorkRequest>()
            val applicationCargos = db.cargoDao().getAllCargosByApplicationId(applicationId)
            val deleted = applicationCargos.filter { !cargoIds.contains(it.id) }
            deleted.forEach {
                it.applicationId = null
            }
            db.incomeCargoWithCargosDao().insertAllCargos(deleted)
            cargoIds.forEach {
                val cargo = db.cargoDao().getCargo(it)
                cargo.applicationId
                db.cargoDao().insert(cargo)
                val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargo.barcode)
                val cargoWorkRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                    .setConstraints(constraint).setInputData(cargoBarcodeData).build()
                cargoWorkRequestList.add(cargoWorkRequest)
            }
            WorkManager.getInstance(context).beginWith(workRequest).then(cargoWorkRequestList)
                .enqueue()
    }

}