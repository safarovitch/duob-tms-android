package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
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
        runBlocking {
            val lastPoint = dataStoreManager.applicationLastPoint.first()
            val applications = api.getApplications(lastPoint, dataStoreManager.warehouseId.first())
            db.applicationDao().insert(applications.map { it.toEntity() })
            dataStoreManager.storeValue(
                longPreferencesKey("application_last_point"),
                if (applications.isNotEmpty()) applications.last().syncDate else lastPoint
            )
        }
    }

    fun getApplications(): List<Application> {
        return runBlocking(Dispatchers.IO) { db.applicationDao().getAll().map { it.toDto() } }
    }

    fun getClients(): List<Client> {
        return runBlocking(Dispatchers.IO) { db.clientDao().getAll().map { it.toDto() } }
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

    fun createApplication(cargoIds: List<String>, clientId: Long, amount: Double) {
        val application = Application(
            id = UUID.randomUUID().toString(),
            clientId = clientId,
            amount = amount,
            status = CargoStatus.PENDING
        ).toEntity()
        db.applicationDao().insert(listOf(application))

        val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true).build()
        val applicationId = workDataOf("APPLICATION_ID" to application.id)
        val workRequest = OneTimeWorkRequestBuilder<ApplicationSyncToServerWorker>()
            .setConstraints(constraint).setInputData(applicationId).build()
        WorkManager.getInstance(context).enqueue(workRequest)

        cargoIds.forEach {
            val cargo = db.cargoDao().getCargo(it)
            cargo.applicationId = application.id
            db.cargoDao().insert(cargo)
            val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargo.barcode)
            val cargoWorkRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                .setConstraints(constraint).setInputData(cargoBarcodeData).build()
            WorkManager.getInstance(context).enqueue(cargoWorkRequest)
        }
    }

    fun syncApplication(applicationId: String?) {
        if (applicationId != null) {
            runBlocking {
                val application = db.applicationDao().getById(applicationId = applicationId).toDto()
                api.postApplication(listOf(application))
            }
        } else {
            throw Exception()
        }
    }

    fun changeApplicationStatus(applicationId: String) {
        runBlocking {
            val constraint =
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true).build()
            val application = db.applicationDao().getById(applicationId)
            application.status = CargoStatus.ISSUED
            if (application.status == CargoStatus.PAID) {
                db.cargoDao().getAllCargosByApplicationId(applicationId).forEach { cargo ->
                    cargo.status = CargoStatus.ISSUED
                    val userName = runBlocking { dataStoreManager.userName }
                    cargo.description =
                        "Пользователь - ${userName.first()}, " + if (cargo.roadId != null) "Рейс - №${cargo.roadId};" else "Склад - ${
                            db.warehouseDao().getWarehouseById(cargo.warehouseId ?: 1L).name
                        }; \n"
                    cargo.roadId = null
                    cargo.warehouseId = null
                    cargo.arrivalDate = null
                    cargo.dateOfIssue = LocalDateTime.now()
                    db.cargoDao().insert(cargo)

                    val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargo.barcode)
                    val workRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                        .setConstraints(constraint).setInputData(cargoBarcodeData).build()
                    WorkManager.getInstance(context).enqueue(workRequest)
                }
            }
            db.applicationDao().insert(listOf(application))
            val applicationIdData = workDataOf("APPLICATION_ID" to application.id)
            val workRequest = OneTimeWorkRequestBuilder<ApplicationSyncToServerWorker>()
                .setConstraints(constraint).setInputData(applicationIdData).build()
            WorkManager.getInstance(context).enqueue(workRequest)
        }
    }
}