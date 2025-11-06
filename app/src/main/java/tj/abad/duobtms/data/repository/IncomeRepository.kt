package tj.abad.duobtms.data.repository

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.model.SyncStatus
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_LOADING
import tj.abad.duobtms.data.remote.api.IncomeApi
import tj.abad.duobtms.data.remote.model.*
import tj.abad.duobtms.ui.income.income.Answer
import tj.abad.duobtms.ui.income.income.IncomeResult
import tj.abad.duobtms.ui.income.income.Question
import tj.abad.duobtms.ui.income.income.Survey
import tj.abad.duobtms.utils.getCargoCalculations
import tj.abad.duobtms.work.workers.SyncCargoWorker
import tj.abad.duobtms.work.workers.SyncIncomeCargoWorker
import tj.abad.duobtms.work.workers.SyncIncomeFromLocalToServerWorker
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import java.util.concurrent.atomic.AtomicLong

open class IncomeRepository(
    private val api: IncomeApi,
    private val db: AppDatabase,
    val dataStoreManager: DataStoreManager,
    val context: Context
) {

    suspend fun getAllIncomeCargo(): List<IncomeCargo> {
        val incomesCargos = mutableListOf<IncomeCargo>()
        db.incomeCargoWithCargosDao()
            .getAllIncomeCargosWithCargos(dataStoreManager.warehouseId.first()).forEach {
                val ic = it.toDto()
                incomesCargos.add(ic)
            }

        return incomesCargos
    }

    suspend fun postIncomeCargo(result: List<Answer<*>>): List<IncomeCargo> {
        val incomesCargos = getIncomeCargo(result)
        val userName = dataStoreManager.userName.first()
        incomesCargos.forEach { incomeCargo ->
            incomeCargo.cargoDtos.forEach {
            }
            val cargosEntity = incomeCargo.cargoDtos.map { it.toEntity() }
            cargosEntity.forEach { cargo ->
                cargo.description += "Пользователь - ${userName}, " + if (cargo.roadId != null) "Рейс - №${cargo.roadId};" else "Склад - ${
                    db.warehouseDao().getWarehouseById(cargo.warehouseId ?: 1L).name
                }; \n"
            }
            val incomeCargoEntity = incomeCargo.toEntity()

            val incomeId = db.incomeCargoWithCargosDao()
                .insert(incomeCargoEntity = incomeCargoEntity, cargoEntities = cargosEntity)

            val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build()
            val inputIncomeId = workDataOf("INCOME_ID" to incomeId)
            val workRequest = OneTimeWorkRequestBuilder<SyncIncomeFromLocalToServerWorker>()
                .setConstraints(constraint)
                .setInputData(inputIncomeId)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueue(workRequest)
        }
        return incomesCargos
    }

    suspend fun getUnsyncedIncomeCargos(): List<tj.abad.duobtms.data.local.model.IncomeCargoEntity> {
        return db.incomeCargoWithCargosDao().getUnsyncedIncomeCargos()
    }

    fun syncIncomeFromLocalToServer(incomeId: String) {
        runBlocking(Dispatchers.IO) {
            val income = db.incomeCargoWithCargosDao().getIncomeCargoById(incomeId)
            val incomeCargoEntity = income.incomeCargoEntity
            val cargoDtos = income.cargo.map { it.toDto() }
            val incomeDto = incomeCargoEntity.toDto()
            incomeDto.cargoDtos = cargoDtos
            
            // Mark as syncing
            incomeCargoEntity.syncStatus = SyncStatus.SYNCING
            incomeCargoEntity.lastSyncAttempt = System.currentTimeMillis()
            db.incomeCargoWithCargosDao().insert(incomeCargoEntity)
            
            try {
                api.postIncomeCargo(incomeDto)
                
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
        }
    }

    fun getCargoInformationByBarcode(barcode: String): IncomeCargo? {
        val icOrNull = runBlocking(Dispatchers.IO) {
            db.incomeCargoWithCargosDao().getCargoInformationByBarcode(barcode)
        }

        return if (icOrNull != null) {
            val ic = icOrNull.toDto()
            runBlocking(Dispatchers.IO) {
                ic.clientDto = db.clientDao().getClient(ic.clientId)?.toDto()
                ic.tariffDto = db.tariffDao().getTariffById(ic.tariffId)?.toDto()
                ic.cargoTypeDto = db.cargoTypeDao().getCargoTypeById(ic.cargoTypeId)?.toDto()
            }
            ic
        } else null
    }

    fun getCargoByBarcode(barcode: String): Cargo? {
        return runBlocking(Dispatchers.IO) {
            db.cargoDao().getCargoByBarcode(barcode)?.toDto()
        }
    }

    suspend fun returnCargo(cargo: Cargo, onSuccess: () -> Unit) {
        val list = db.incomeCargoWithCargosDao().getCargoEntitiesByIncomeId(cargo.incomeCargoId)
        list.forEach { cargoEntity ->
            cargoEntity.status = CargoStatus.RETURNED
            cargoEntity.warehouseId = null
            cargoEntity.dateOfReturn = LocalDateTime.now()
            db.cargoDao().insert(cargoEntity)

            val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargo.barcode)
            val constraint =
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true).build()
            val workRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                .setConstraints(constraint)
                .setInputData(cargoBarcodeData)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueue(workRequest)
        }
        onSuccess()
    }

    fun editCargo(barcode: String, cargoDimensionsModel: CargoDimensionsModel) {
        runBlocking(Dispatchers.IO) {
            val incomeCargo = db.incomeCargoWithCargosDao().getCargoInformationByBarcode(barcode)
            val tariff = db.tariffDao().getTariffById(incomeCargo!!.tariffId)
            val cargoType = db.cargoTypeDao().getCargoTypeById(incomeCargo.cargoTypeId)
            cargoDimensionsModel.groupCargo = incomeCargo.groupCargo
            cargoDimensionsModel.quantity = incomeCargo.qtyInGroup.toString()
            val calc = getCargoCalculations(
                cargoType = cargoType!!.toDto(),
                dimensions = cargoDimensionsModel,
                calcType = incomeCargo.typeCalculation,
                tariff = tariff!!.toDto(),
                manualPrice = incomeCargo.priceOne,
            )
            val updateBy = runBlocking(Dispatchers.IO) { dataStoreManager.userName.first() }
            incomeCargo.cWeight = cargoDimensionsModel.cWeight.toDoubleOrNull() ?: 0.0
            incomeCargo.cLength = cargoDimensionsModel.cLength.toDoubleOrNull() ?: 0.0
            incomeCargo.cWidth = cargoDimensionsModel.cWidth.toDoubleOrNull() ?: 0.0
            incomeCargo.cHeight = cargoDimensionsModel.cHeight.toDoubleOrNull() ?: 0.0
            incomeCargo.priceOne = calc.priceOne
            incomeCargo.totalWeight = calc.totalWeight
            incomeCargo.priceOneVolume = calc.priceOneVolume
            incomeCargo.updatedDate = LocalDateTime.now()
            incomeCargo.totalVolume = calc.totalVolume
            incomeCargo.updatedBy = updateBy
            incomeCargo.amount =
                if (incomeCargo.groupCargo) calc.totalPrice else (calc.totalPrice / incomeCargo.qtyInGroup)
            incomeCargo.discount = calc.discount
            db.incomeCargoWithCargosDao().insert(incomeCargo)
            val incomeCargoData = workDataOf("id" to incomeCargo.UUID)
            val constraint =
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true).build()

            val incomeWorkRequest = OneTimeWorkRequestBuilder<SyncIncomeCargoWorker>()
                .setConstraints(constraint)
                .setInputData(incomeCargoData)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueue(incomeWorkRequest)
        }
    }

    suspend fun deleteCargo(cargo: Cargo, onSuccess: () -> Unit) {
            val updatedBy = dataStoreManager.userName.first()
            val incomeCargo =
                db.incomeCargoWithCargosDao().getCargoInformationByBarcode(cargo.barcode)
            if (incomeCargo != null && incomeCargo.groupCargo) {
                if (incomeCargo.qtyInGroup > 1) {
                    incomeCargo.updatedBy = updatedBy
                    incomeCargo.qtyInGroup -= 1
                } else if (incomeCargo.qtyInGroup == 1) {
                    incomeCargo.updatedBy = updatedBy
                    incomeCargo.deleted = true
                }
            } else if (incomeCargo != null && !incomeCargo.groupCargo) {
                incomeCargo.updatedBy = updatedBy
                incomeCargo.deleted = true
            }
            if (incomeCargo != null) db.incomeCargoWithCargosDao().insert(incomeCargo)
            val cargoBarcodeData = workDataOf("CARGO_BARCODE" to cargo.barcode)
            val incomeCargoData = workDataOf("id" to incomeCargo!!.UUID)
            val constraint =
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true).build()

            val incomeWorkRequest = OneTimeWorkRequestBuilder<SyncIncomeCargoWorker>()
                .setConstraints(constraint)
                .setInputData(incomeCargoData)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueue(incomeWorkRequest)

            cargo.deleted = true
            db.cargoDao().insert(cargo.toEntity())
            val cargoWorkRequest = OneTimeWorkRequestBuilder<SyncCargoWorker>()
                .setConstraints(constraint).setInputData(cargoBarcodeData).build()
            WorkManager.getInstance(context).enqueue(cargoWorkRequest)
            onSuccess()
    }


    fun syncIncomeCargoFromServerToLocal() {
        runBlocking(Dispatchers.IO) {
            dataStoreManager.storeValue(IS_LOADING, true)
            val incomeCargoLastPoint = dataStoreManager.incomeCargoLastPoint.first()
            val pages = api.getIncomesCargosPages(incomeCargoLastPoint)
            var i = 0
            while (i < pages.pages) {
                i++
                val incomeEntity = api.getIncomesCargos(incomeCargoLastPoint, i)
                db.incomeCargoWithCargosDao()
                    .insertAllIncomeCargos(incomeEntity.map { it.toEntity() })
                dataStoreManager.storeValue(
                    longPreferencesKey("income_cargos_last_point"),
                    if (incomeEntity.isNotEmpty()) incomeEntity.last().syncDate else incomeCargoLastPoint
                )
            }
            dataStoreManager.storeValue(IS_LOADING, false)
        }
        runBlocking(Dispatchers.IO) {
            db.incomeCargoWithCargosDao().deleteArchived()
        }
    }

    fun syncCargoFromServerToLocal() {
        runBlocking(Dispatchers.IO) {
            dataStoreManager.storeValue(IS_LOADING, true)
            val cargoLastPoint = dataStoreManager.cargoLastPoint.first()
            val pages = api.getIncomesCargosPages(cargoLastPoint)
            var i = 0
            while (i < pages.pages) {
                i++
                val cargos = api.getCargos(cargoLastPoint,i)
                db.incomeCargoWithCargosDao().insertAllCargos(cargos.map { it.toEntity() })
                dataStoreManager.storeValue(
                    longPreferencesKey("cargos_last_point"),
                    if (cargos.isNotEmpty()) cargos.last().syncDate else cargoLastPoint
                )
            }
            dataStoreManager.storeValue(IS_LOADING, false)
        }
        runBlocking(Dispatchers.IO) {
            db.cargoDao().deleteArchived()
        }
    }


    private fun createIncomeCargo(
        result: List<Answer<*>>,
        userId: Long,
        dimensions: CargoDimensionsModel,
        calculations: CargoCalculationModel
    ): IncomeCargo {
        val warehouseId = runBlocking(Dispatchers.IO) { dataStoreManager.warehouseId.first() }
        return IncomeCargo(
            id = null,
            deleted = false,
            weightCargo = dimensions.cWeight.toDouble(),
            lengthCargo = dimensions.cLength.toDouble(),
            widthCargo = dimensions.cWidth.toDouble(),
            heightCargo = dimensions.cHeight.toDouble(),
            groupCargo = dimensions.groupCargo,
            qtyInGroup = if (dimensions.groupCargo) dimensions.quantity.toInt() else 1,
            typeCalculation = calculations.typeCalculation,
            priceOne = calculations.priceOne,
            discount = if (dimensions.groupCargo) calculations.discount else (calculations.discount / dimensions.quantity.toInt()),
            totalWeight = if (dimensions.groupCargo) calculations.totalWeight else (calculations.totalWeight / dimensions.quantity.toInt()),
            amount = if (dimensions.groupCargo) calculations.totalPrice else (calculations.totalPrice / dimensions.quantity.toInt()),
            priceOneVolume = calculations.priceOneVolume,
            totalVolume = calculations.volume,
            createdBy = userId,
            productId = if (warehouseId != 0L) (result[4] as Answer.ProductAnswer).answer.id!! else (result[5] as Answer.ProductAnswer).answer.id!!,
            customCodeId = if (warehouseId != 0L) (result[5] as Answer.CustomsCodeAnswer).answer.id!! else (result[6] as Answer.CustomsCodeAnswer).answer.id!!,
            warehouseId = if (warehouseId != 0L) warehouseId else (result[0] as Answer.WarehouseAnswer).answer.id!!,
            clientId = if (warehouseId != 0L) (result[0] as Answer.ClientAnswer).answer.id!! else (result[1] as Answer.ClientAnswer).answer.id!!,
            providerId = if (warehouseId != 0L) (result[1] as Answer.ProviderAnswer).answer.id!! else (result[2] as Answer.ProviderAnswer).answer.id!!,
            cargoTypeId = if (warehouseId != 0L) (result[2] as Answer.CargoTypeAnswer).answer.id!! else (result[3] as Answer.CargoTypeAnswer).answer.id!!,
            tariffId = if (warehouseId != 0L) (result[3] as Answer.TariffAnswer).answer.id!! else (result[4] as Answer.TariffAnswer).answer.id!!
        )
    }

    @SuppressLint("DefaultLocale")
    private fun getIncomeCargo(result: List<Answer<*>>): MutableList<IncomeCargo> {
        val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        val warehouseId = runBlocking(Dispatchers.IO) { dataStoreManager.warehouseId.first() }
        val dimensions =
            if (warehouseId != 0L) (result[6] as Answer.Dimensions).answer else (result[7] as Answer.Dimensions).answer
        val calculations =
            if (warehouseId != 0L) (result[7] as Answer.Calculations).answer else (result[8] as Answer.Calculations).answer
        val userId = runBlocking(Dispatchers.IO) {
            dataStoreManager.userId.first()
        }

        val incomes = mutableListOf<IncomeCargo>()
        val cargoDtos = mutableListOf<Cargo>()

        if (!dimensions.groupCargo) {
            for (i in 0 until dimensions.quantity.toInt()) {
                val incomeCargo = createIncomeCargo(result, userId, dimensions, calculations)
                incomeCargo.id = UUID.randomUUID().toString()
                incomeCargo.cargoDtos = listOf(
                    Cargo(
                        id = UUID.randomUUID().toString(),
                        deleted = false,
                        barcode = AtomicLong(
                            LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()
                                .toEpochMilli() + i.toLong()
                        ).toString(),
                        syncDate = 0,
                        incomeCargoId = incomeCargo.id!!,
                        warehouseId = if (warehouseId != 0L) warehouseId else (result[0] as Answer.WarehouseAnswer).answer.id!!,
                        status = CargoStatus.FORMALIZED,
                        createdDate = dateFormatter.format(LocalDateTime.now())
                    )
                )
                incomes.add(incomeCargo)
            }
        } else {
            val incomeCargo = createIncomeCargo(result, userId, dimensions, calculations)
            incomeCargo.id = UUID.randomUUID().toString()
            for (i in 0 until incomeCargo.qtyInGroup) {
                cargoDtos.add(
                    Cargo(
                        id = UUID.randomUUID().toString(),
                        deleted = false,
                        barcode = AtomicLong(
                            LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()
                                .toEpochMilli() + i.toLong()
                        ).toString(),
                        syncDate = 0,
                        incomeCargoId = incomeCargo.id!!,
                        warehouseId = if (warehouseId != 0L) warehouseId else (result[0] as Answer.WarehouseAnswer).answer.id!!,
                        status = CargoStatus.FORMALIZED,
                        createdDate = dateFormatter.format(LocalDateTime.now())
                    )
                )
            }

            incomeCargo.cargoDtos = cargoDtos
            incomes.add(incomeCargo)
        }

        return incomes
    }

    private val incomeSteps = mutableListOf(
        Question(
            id = 1,
            questionText = "Выберите филиал",
            description = "Выберите филиал (склад) в котором оформляете груз"
        ),
        Question(
            id = 2,
            questionText = "Выберите код клиента",
            description = null
        ),
        Question(
            id = 3,
            questionText = "Выберите поставщика",
            description = null
        ),
        Question(
            id = 4,
            questionText = "Выберите вид груза",
            description = null
        ),
        Question(
            id = 5,
            questionText = "Выберите тариф",
            description = null
        ),
        Question(
            id = 6,
            questionText = "Выберите наименование",
            description = null
        ),
        Question(
            id = 7,
            questionText = "Выберите томоженный код",
            description = null
        ),
        Question(
            id = 8,
            questionText = "Выберите габариты",
            description = null
        ),
        Question(
            id = 9,
            questionText = "Расчет стоимости",
            description = null
        )
    )
    private val survey = Survey(
        title = "Оформление груза",
        steps = incomeSteps
    )


    fun getSurvey() = survey

    fun getIncomeResult(answers: List<Answer<*>>): IncomeResult {

        return IncomeResult(
            result = answers,
        )
    }

}