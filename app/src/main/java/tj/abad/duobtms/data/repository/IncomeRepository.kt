package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import tj.abad.duobtms.R
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.IncomeApi
import tj.abad.duobtms.data.remote.model.*
import tj.abad.duobtms.ui.income.survey.Answer
import tj.abad.duobtms.ui.income.survey.Question
import tj.abad.duobtms.ui.income.survey.Survey
import tj.abad.duobtms.ui.income.survey.SurveyResult
import tj.abad.duobtms.work.workers.ConstantsWorker
import java.util.*

open class IncomeRepository(
    private val api: IncomeApi,
    private val db: AppDatabase,
    val dataStoreManager: DataStoreManager,
    val context: Context
) {
    private var warehousesList: List<Warehouse> = listOf()

    fun postIncomeCargo(result: List<Answer<*>>) {
        val incomeCargo = getIncomeCargo(result)
        val cargosEntity = incomeCargo.cargoDtos.map { it.toEntity() }
        val incomeCargoEntity = incomeCargo.toEntity()
        db.incomeCargoWithCargosDao().insert(incomeCargoEntity)
        val c = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true).build()
        val x = OneTimeWorkRequestBuilder<ConstantsWorker>().setConstraints(c).build()
        WorkManager.getInstance(context).enqueue(x)
    }

    fun getClients() {
        runBlocking(Dispatchers.IO) {
            try {
                val clients = api.getClients(1L).content
//                clients.forEach { _ ->
                    db.clientDao().insertAll(clients.map { it.toEntity() })
                    print("YOHUUUU")
//                }
            } catch (e: Exception) {

            }

        }
    }

    private fun getIncomeCargo(result: List<Answer<*>>): IncomeCargo {
        val incomeCargoId = UUID.randomUUID().toString()
        val dimensions = (result[7] as Answer.Dimensions).answer
        Timber.d(result.toString())
        val userId = runBlocking(Dispatchers.IO) {
            dataStoreManager.userId.first()
        }
        val calculations = (result[8] as Answer.Calculations).answer
        return IncomeCargo(
            id = incomeCargoId,
            weightCargo = dimensions.cWeight.toDouble(),
            lengthCargo = dimensions.cLength.toDouble(),
            widthCargo = dimensions.cWidth.toDouble(),
            heightCargo = dimensions.cHeight.toDouble(),
            groupCargo = dimensions.groupCargo,
            qtyInGroup = if (dimensions.groupCargo) dimensions.amount.toInt() else 1,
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
            tariffId = (result[4] as Answer.TariffAnswer).answer.id!!,
            cargoDtos = listOf(
                Cargo(
                    id = UUID.randomUUID().toString(),
                    barcode = UUID.randomUUID().toString(),
                    syncDate = 0,
                    incomeCargoId = incomeCargoId
                )
            )

        )
    }

    fun getWarehouseList(): Flow<WarehouseObj> = flow {
        emit(api.getWarehouses())
    }
//        .onEach {
//        it.content.forEach {
//            v ->
//            val x  = v
//
//        db.warehouseDao().insert(v.toWarehouseEntity()) } }

//    private var _warehousesList = MutableStateFlow<List<Warehouse>>(listOf())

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

    fun getWarehouseListFromDB(): List<Warehouse> {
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

    @Suppress("UNUSED_PARAMETER")
    fun getSurveyResult(answers: List<Answer<*>>): SurveyResult {

        return SurveyResult(
            library = "Compose",
            result = R.string.survey_result,
            description = R.string.survey_result_description
        )
    }

}