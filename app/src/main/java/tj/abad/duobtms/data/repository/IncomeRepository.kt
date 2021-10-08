package tj.abad.duobtms.data.repository

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.IncomeApi
import tj.abad.duobtms.data.remote.model.*
import tj.abad.duobtms.ui.income.survey.*
import tj.abad.duobtms.work.workers.SyncIncomeFromLocalToServerWorker
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*
import java.util.concurrent.atomic.AtomicLong

open class IncomeRepository(
    private val api: IncomeApi,
    private val db: AppDatabase,
    val dataStoreManager: DataStoreManager,
    val context: Context
) {

    fun getAllIncomeCargo(): List<IncomeCargo> {
        val incomesCargos = mutableListOf<IncomeCargo>()
            runBlocking(Dispatchers.IO) {
                db.incomeCargoWithCargosDao().getAllIncomeCargosWithCargos().forEach {
                   val ic = it.toDto()

                    ic.clientDto = db.clientDao().getClient(ic.clientId)?.toDto()
                    ic.providerDto = db.providerDao().getProvider(ic.providerId)?.toDto()
//                    ic.cargoDtos = it.cargo.map { v -> v.toDto() }
                    ic.cargoDtos = db.incomeCargoWithCargosDao().getIncomeCargoById(it.id!!).cargo.map { v -> v.toDto() }
                    Timber.d(ic.toString())
                    incomesCargos.add(ic)
                }

            }
        return incomesCargos
    }

    fun postIncomeCargo(result: List<Answer<*>>): List<IncomeCargo> {
        val incomesCargos = getIncomeCargo(result)
        incomesCargos.forEach { incomeCargo ->
            runBlocking(Dispatchers.IO) {
                val cargosEntity = incomeCargo.cargoDtos.map { it.toEntity() }
                val incomeCargoEntity = incomeCargo.toEntity()

                val incomeId = db.incomeCargoWithCargosDao()
                    .insert(incomeCargoEntity = incomeCargoEntity, cargoEntities = cargosEntity)

                val constraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true).build()
                val inputIncomeId = workDataOf("INCOME_ID" to incomeId)
                val workRequest = OneTimeWorkRequestBuilder<SyncIncomeFromLocalToServerWorker>()
                    .setConstraints(constraint).setInputData(inputIncomeId).build()
                WorkManager.getInstance(context).enqueue(workRequest)
            }
        }
        return incomesCargos
    }

    fun syncIncomeFromLocalToServer(incomeId: Long) {
        runBlocking {
            val income = db.incomeCargoWithCargosDao().getIncomeCargoById(incomeId)
            val cargoDtos = income.cargo.map { it.toDto() }
            val incomeDto = income.incomeCargoEntity.toDto()
            incomeDto.cargoDtos = cargoDtos
            api.postIncomeCargo(listOf(incomeDto))
        }
    }

    fun getCargoInformationByBarcode(barcode: String): IncomeCargo {
        return runBlocking(Dispatchers.IO) {
            val ic = db.incomeCargoWithCargosDao().getCargoInformationByBarcode(barcode).toDto()
            ic.clientDto = db.clientDao().getClient(ic.clientId)?.toDto()
            ic.tariffDto = db.tariffDao().getTariffById(ic.tariffId)?.toDto()
            ic.cargoTypeDto = db.cargoTypeDao().getCargoTypeById(ic.cargoTypeId)?.toDto()
            ic
        }
//                    ic.cargoDtos = it.cargo.map { v -> v.toDto() }
//        ic.cargoDtos = db.incomeCargoWithCargosDao().getIncomeCargoById(it.id!!).cargo.map { v -> v.toDto() }

    }

    fun syncIncomeFromServerToLocal() {
        runBlocking {
            val lastPoint = dataStoreManager.incomeLastPoint.first()
            val income = api.getIncomesCargos(lastPoint)

            income.forEach { incomeCargo ->
                val cargosEntity = incomeCargo.cargoDtos.map { it.toEntity() }
                val incomeCargoEntity = incomeCargo.toEntity()

                db.incomeCargoWithCargosDao()
                    .insert(incomeCargoEntity = incomeCargoEntity, cargoEntities = cargosEntity)

            }
            dataStoreManager.storeValue(longPreferencesKey("income_last_point"), Date().time)
        }
    }

    fun syncConstants() {
        runBlocking {
            val lastPoint = dataStoreManager.constantsLastPoint.first()
            getNewClients(lastPoint)
            getNewCargoTypes(lastPoint)
            getNewCustomCodes(lastPoint)
//            getNewEmployees(lastPoint) //enable if there is need of employee
            getNewProducts(lastPoint)
            getNewProviders(lastPoint)
            getNewTariffs(lastPoint)
            getNewWarehouses(lastPoint)
            dataStoreManager.storeValue(longPreferencesKey("constants_last_point"), Date().time)
        }
    }

    private fun getNewClients(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val clients = api.getClients(lastPoint)
            db.clientDao().insertAll(clients.map { it.toEntity() })
        }
    }

    private fun getNewProviders(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val providers = api.getProviders(lastPoint)
            db.providerDao().insertAll(providers.map { it.toEntity() })
        }
    }

    private fun getNewProducts(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val products = api.getProducts(lastPoint)
            db.productDao().insertAll(products.map { it.toEntity() })
        }
    }

    private fun getNewWarehouses(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val warehouses = api.getWarehouses(lastPoint)
            db.warehouseDao().insertAll(warehouses.map { it.toEntity() })
        }
    }

    private fun getNewCargoTypes(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val cargoTypes = api.getCargoTypes(lastPoint)
            db.cargoTypeDao().insertAll(cargoTypes.map { it.toEntity() })
        }
    }

    private fun getNewTariffs(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val tariffs = api.getTariffs(lastPoint)
            db.tariffDao().insertAll(tariffs.map { it.toEntity() })
        }
    }

    private fun getNewCustomCodes(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val customsCodes = api.getCustomsCodes(lastPoint)
            db.customsCodeDao().insertAll(customsCodes.map { it.toEntity() })
        }
    }

    private fun getNewEmployees(lastPoint: Long) {
        runBlocking(Dispatchers.IO) {
            val employees = api.getEmployees(lastPoint)
            db.employeeDao().insertAll(employees.map { it.toEntity() })
        }
    }

    fun createIncomeCargo(
        result: List<Answer<*>>,
        userId: Long,
        dimensions: CargoDimensionsModel,
        calculations: CargoCalculationModel
    ): IncomeCargo {
        return IncomeCargo(
            id = null,
            weightCargo = dimensions.cWeight.toDouble(),
            lengthCargo = dimensions.cLength.toDouble(),
            widthCargo = dimensions.cWidth.toDouble(),
            heightCargo = dimensions.cHeight.toDouble(),
            groupCargo = dimensions.groupCargo,
            qtyInGroup = dimensions.quantity.toInt(),
            typeCalculation = calculations.typeCalculation,
            priceOne = calculations.priceOne,
            totalWeight = calculations.totalWeight,
            amount = calculations.totalPrice,
            priceOneVolume = calculations.priceOneVolume,
            totalVolume = calculations.totalVolume,
            createdBy = userId,
            productId = (result[5] as Answer.ProductAnswer).answer.id!!,
            customCodeId = (result[6] as Answer.CustomsCodeAnswer).answer.id!!,
            warehouseId = (result[0] as Answer.WarehouseAnswer).answer.id!!,
            clientId = (result[1] as Answer.ClientAnswer).answer.id!!,
            providerId = (result[2] as Answer.ProviderAnswer).answer.id!!,
            cargoTypeId = (result[3] as Answer.CargoTypeAnswer).answer.id!!,
            tariffId = (result[4] as Answer.TariffAnswer).answer.id!!
        )
    }

    @SuppressLint("DefaultLocale")
    private fun getIncomeCargo(result: List<Answer<*>>): MutableList<IncomeCargo> {
        val dimensions = (result[7] as Answer.Dimensions).answer
        val calculations = (result[8] as Answer.Calculations).answer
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
                        barcode = AtomicLong(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()).toString(),
                        syncDate = 0,
                        incomeCargoId = incomeCargo.id!!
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
                        barcode = AtomicLong(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()).toString(),
                        syncDate = 0,
                        incomeCargoId = incomeCargo.id!!
                    )
                )
            }

            incomeCargo.cargoDtos = cargoDtos
            incomes.add(incomeCargo)
        }

        return incomes
    }

    fun getClientList(): List<Client> {
        return db.clientDao().getAll().map { it.toDto() }
    }

    fun getProviderList(): List<Provider> {
        return db.providerDao().getAll().map { it.toDto() }
    }

    fun getCargoTypesList(): List<CargoType> {
        return db.cargoTypeDao().getAll().map { it.toDto() }
    }

    fun getProductList(): List<Product> {
        return db.productDao().getAll().map { it.toDto() }
    }

    fun getTariffList(): List<Tariff> {
        return db.tariffDao().getAll().map { it.toDto() }
    }

    fun getCustomsCodeList(): List<CustomsCode> {
        return db.customsCodeDao().getAll().map { it.toDto() }
    }

    fun getWarehouseList(): List<Warehouse> {
        return db.warehouseDao().getAll().map { it.toDto() }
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
            questionText = "Выберите тип расчета",
            description = null
        ),

        ).toList()
    private val survey = Survey(
        title = "Оформление груза",
        steps = incomeSteps
    )


    suspend fun getSurvey() = survey

    fun getIncomeResult(answers: List<Answer<*>>): IncomeResult {

        return IncomeResult(
            result = answers,
        )
    }

}