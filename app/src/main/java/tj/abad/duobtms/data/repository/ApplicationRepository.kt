package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.cache.CacheManager
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.model.SyncStatus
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
    private val context: Context,
    private val cacheManager: CacheManager
) {

    suspend fun getNewApplications() {
        dataStoreManager.storeValue(IS_LOADING, true)
        val lastPoint = dataStoreManager.applicationLastPoint.first()
        val applications = api.getApplications(lastPoint, dataStoreManager.warehouseId.first())
        db.applicationDao().insert(applications.map { it.toEntity() })
        dataStoreManager.storeValue(
            longPreferencesKey("application_last_point"),
            if (applications.isNotEmpty()) applications.last().syncDate else lastPoint
        )
        dataStoreManager.storeValue(IS_LOADING, false)
        db.applicationDao().deleteArchived()
    }

    suspend fun getApplications(): List<Application> {
        dataStoreManager.storeValue(IS_LOADING, true)
        val applications = db.applicationDao().getAllWithClients(CargoStatus.ISSUED).map { it.toDto() }
        dataStoreManager.storeValue(IS_LOADING, false)
        return applications
    }

    suspend fun getApplicationById(applicationId: String): Application {
        return db.applicationDao().getById(applicationId).toDto()
    }

    suspend fun getAllCargoStorages(): List<CargoStorage> {
        // Check cache first
        val cachedCargoStorages = cacheManager.getCargoStorages()
        if (cachedCargoStorages != null) {
            return cachedCargoStorages
        }
        
        // If not in cache, fetch from database
        val cargoStorages = db.cargoStorageDao().getAll().map { it.toDto() }
        
        // Cache the results
        cacheManager.putCargoStorages(cargoStorages)
        
        return cargoStorages
    }

    suspend fun getApplicationByClientId(clientId: Long): Application? {
        return db.applicationDao().getByClientId(clientId)?.toDto()
    }

    suspend fun getApplicationCargos(applicationId: String): List<IncomeCargo> {
        dataStoreManager.storeValue(IS_LOADING, true)
        val incomesCargos = db.incomeCargoWithCargosDao().getCargosWithIncomeCargoAndClient(applicationId)
            .map { it.toIncomeCargo() }
        dataStoreManager.storeValue(IS_LOADING, false)
        return incomesCargos
    }

    suspend fun getClients(search: String): List<Client> {
        // Check cache first
        val cachedClients = cacheManager.getClients(search)
        if (cachedClients != null) {
            return cachedClients
        }
        
        // If not in cache, fetch from database
        val clients = db.clientDao().getAll("%$search%").map { it.toDto() }
        
        // Cache the results
        cacheManager.putClients(search, clients)
        
        return clients
    }

    suspend fun getClientById(clientId: Long): Client? {
        // Check cache first
        val cachedClient = cacheManager.getClient(clientId)
        if (cachedClient != null) {
            return cachedClient
        }
        
        // If not in cache, fetch from database
        val client = db.clientDao().getClient(clientId)?.toDto()
        
        // Cache the result if found
        if (client != null) {
            cacheManager.putClient(client)
        }
        
        return client
    }

    suspend fun getCargoByBarcode(barcode: String): Cargo? {
        return db.cargoDao().getCargoByBarcode(barcode)?.toDto()
    }

    suspend fun getCargoInformationByBarcode(
        barcode: String,
        cargoDtos: List<Cargo>? = null
    ): IncomeCargo? {
        val icOrNull = db.incomeCargoWithCargosDao().getCargoInformationByBarcode(barcode)
        return if (icOrNull != null) {
            val ic = icOrNull.toDto()
            ic.clientDto = db.clientDao().getClient(ic.clientId)?.toDto()
//            ic.tariffDto = db.tariffDao().getTariffById(ic.tariffId)?.toDto()
//            ic.cargoTypeDto = db.cargoTypeDao().getCargoTypeById(ic.cargoTypeId)?.toDto()
            ic.cargoDtos = cargoDtos ?: listOf(db.cargoDao().getCargoByBarcode(barcode)!!.toDto())
            ic
        } else null
    }

    suspend fun createApplication(
        cargoIds: List<String>,
        clientId: Long,
        amount: Double,
        numberVehicle: String
    ) {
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
        
        // Use batch update for better performance
        db.cargoDao().updateCargosForApplication(cargoIds, application.id, CargoStatus.WAITING)
        db.applicationDao().insert(listOf(application))
        
        // Clear relevant caches
        cacheManager.clearClientCache()

        val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true).build()
        val applicationId =
            workDataOf("APPLICATION_ID" to application.id, "IS_UPDATING" to false)
        val workRequest = OneTimeWorkRequestBuilder<ApplicationSyncToServerWorker>()
            .setConstraints(constraint)
            .setInputData(applicationId)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        val cargoWorkRequestList = mutableListOf<OneTimeWorkRequest>()

        cargoIds.forEach {
            val cargo = db.cargoDao().getCargo(it)
            cargo.applicationId = application.id
            db.cargoDao().insert(cargo)
            val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargo.barcode)
            val cargoWorkRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                .setConstraints(constraint)
                .setInputData(cargoBarcodeData)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            cargoWorkRequestList.add(cargoWorkRequest)
        }
        WorkManager.getInstance(context).beginWith(workRequest).then(cargoWorkRequestList)
            .enqueue()
    }

    suspend fun createDraftApplication(
        cargoIds: List<String>,
        clientId: Long,
        amount: Double,
        numberVehicle: String?
    ) {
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

    suspend fun changeDraftApplication(
        applicationId: String,
        cargoIds: List<String>,
        amount: Double,
        numberVehicle: String?,
        onSuccess: () -> Unit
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
        onSuccess()
    }

    suspend fun getUnsyncedApplications(): List<tj.abad.duobtms.data.local.model.ApplicationEntity> {
        // First, recover any stuck SYNCING items (older than 5 minutes)
        recoverStuckSyncingApplications()
        return db.applicationDao().getUnsyncedApplications()
    }
    
    private suspend fun recoverStuckSyncingApplications() {
        val fiveMinutesAgo = System.currentTimeMillis() - (5 * 60 * 1000) // 5 minutes in milliseconds
        val stuckApplications = db.applicationDao().getStuckSyncingApplications(
            SyncStatus.SYNCING,
            fiveMinutesAgo
        )
        
        if (stuckApplications.isNotEmpty()) {
            val ids = stuckApplications.map { it.id }
            db.applicationDao().updateSyncStatus(ids, SyncStatus.NOT_SYNCED)
        }
    }

    suspend fun syncApplication(applicationId: String?, isUpdating: Boolean) {
        if (applicationId != null) {
            val applicationEntity = db.applicationDao().getById(applicationId = applicationId)
            val application = applicationEntity.toDto()
            
            // Mark as syncing
            applicationEntity.syncStatus = SyncStatus.SYNCING
            applicationEntity.lastSyncAttempt = System.currentTimeMillis()
            db.applicationDao().insert(listOf(applicationEntity))
            
            try {
                if (isUpdating) {
                    api.updateApplication(application)
                } else {
                    api.postApplication(application)
                }
                
                // Mark as synced on success
                applicationEntity.syncStatus = SyncStatus.SYNCED
                applicationEntity.lastSyncAttempt = System.currentTimeMillis()
                db.applicationDao().insert(listOf(applicationEntity))
            } catch (e: Exception) {
                // Mark as failed on error
                applicationEntity.syncStatus = SyncStatus.FAILED
                applicationEntity.lastSyncAttempt = System.currentTimeMillis()
                db.applicationDao().insert(listOf(applicationEntity))
                throw e
            }
        } else {
            throw Exception("Application ID is null")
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
                cargo.description +=
                    "Пользователь - ${userName.first()}, " + "Склад - ${
                        db.warehouseDao().getWarehouseById(cargo.warehouseId ?: 1L).name
                    }; Груз выдан! \n"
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
            .setConstraints(constraint)
            .setInputData(applicationIdData)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).beginWith(workRequest).then(cargoWorkRequestList)
            .enqueue()
        dataStoreManager.storeValue(IS_LOADING, false)
        onSuccess()
    }

    suspend fun sendDraftApplication(
        applicationId: String,
        cargoIds: List<String>,
        amount: Double,
        numberVehicle: String,
        onSuccess: () -> Unit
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
            .setConstraints(constraint)
            .setInputData(applicationData)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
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
                .setConstraints(constraint)
                .setInputData(cargoBarcodeData)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            cargoWorkRequestList.add(cargoWorkRequest)
        }
        WorkManager.getInstance(context).beginWith(workRequest).then(cargoWorkRequestList)
            .enqueue()
        onSuccess()
    }

}