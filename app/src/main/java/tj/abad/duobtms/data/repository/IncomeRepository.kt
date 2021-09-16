package tj.abad.duobtms.data.repository

import kotlinx.coroutines.flow.*
import tj.abad.duobtms.R
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.mapper.toWarehouse
import tj.abad.duobtms.data.mapper.toWarehouseEntity
import tj.abad.duobtms.data.remote.api.IncomeApi
import tj.abad.duobtms.data.remote.model.*
import tj.abad.duobtms.ui.income.survey.*

open class IncomeRepository (private val api: IncomeApi, private val db: AppDatabase) {
    private var warehousesList: List<Warehouse> = listOf()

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

    fun getClientList(): Flow<ClientObj> = flow {
        emit(api.getClients())
    }
    fun getProviderList(): Flow<ProviderObj> = flow {
        emit(api.getProviders())
    }
    fun getCargoTypesList(): Flow<CargoTypeObj> = flow {
        emit(api.getCargoTypes())
    }
    fun getProductList(): Flow<List<Product>> = flow {
        emit(api.getProducts())
    }
    fun getTariffList(): Flow<TariffObj> = flow {
        emit(api.getTariffs())
    }
    fun getCustomsCodeList(): Flow<CustomsCodeObj> = flow {
        emit(api.getCustomsCodes())
    }

    fun getWarehouseListFromDB(): Flow<List<Warehouse>> = flow { emit(db.warehouseDao().getAll().map { it.toWarehouse() }) }.onEach {
        warehousesList = it }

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