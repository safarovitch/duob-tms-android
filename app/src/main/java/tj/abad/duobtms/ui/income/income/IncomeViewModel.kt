package tj.abad.duobtms.ui.income.income

import androidx.lifecycle.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.model.*
import tj.abad.duobtms.data.repository.ConstantRepository
import tj.abad.duobtms.data.repository.IncomeRepository
import javax.inject.Inject

@HiltViewModel
class IncomeViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository,
    private val constantRepository: ConstantRepository,
    val dataStoreManager: DataStoreManager
) : ViewModel() {

    val warehouseId: LiveData<Long> = dataStoreManager.warehouseId.asLiveData()

    private val _uiState = MutableLiveData<SurveyState>()
    val uiState: LiveData<SurveyState>
        get() = _uiState

    private val _result = MutableLiveData<List<Answer<*>>>()
    val result: LiveData<List<Answer<*>>>
        get() = _result

    private val _incomeCargoResult = MutableLiveData<List<IncomeCargo>>()
    val incomeCargoResult: LiveData<List<IncomeCargo>>
        get() = _incomeCargoResult

    private lateinit var surveyInitialState: SurveyState
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    val _moveToIncomeList = MutableLiveData(false)
    val moveToIncomeList: LiveData<Boolean> = _moveToIncomeList

    val _manualPriceEnabled = MutableLiveData<Boolean>()
    val manualPriceEnabled: LiveData<Boolean> = _manualPriceEnabled
    val _manualPrice = MutableLiveData<String>()
    val manualPrice: LiveData<String> = _manualPrice

    private var _warehouseList = MutableLiveData<List<Warehouse>>()
    val warehouseList: LiveData<List<Warehouse>> = _warehouseList

    private var _clientList = MutableLiveData<List<Client>>()
    val clientList: LiveData<List<Client>> = _clientList

    private var _providerList = MutableLiveData<List<Provider>>()
    val providerList: LiveData<List<Provider>> = _providerList

    private var _cargoTypeList = MutableLiveData<List<CargoType>>()
    val cargoTypeList: LiveData<List<CargoType>> = _cargoTypeList

    private var _tariffList = MutableLiveData<List<Tariff>>()
    val tariffList: LiveData<List<Tariff>> = _tariffList

    private var _productList = MutableLiveData<List<Product>>()
    val productList: LiveData<List<Product>> = _productList

    private var _customsCodeList = MutableLiveData<List<CustomsCode>>()
    val customsCodeList: LiveData<List<CustomsCode>> = _customsCodeList

    init {
        var warehouseId: Long?
        viewModelScope.launch {
            _cargoTypeList.postValue(constantRepository.getCargoTypesList())
            _warehouseList.postValue(constantRepository.getWarehouseList())
            _clientList.postValue(constantRepository.getClientList("%%"))
            val providers = constantRepository.getProviderList("%%")
            android.util.Log.d("IncomeViewModel", "Loaded ${providers.size} providers in init")
            _providerList.postValue(providers)
            _tariffList.postValue(constantRepository.getTariffList())
            _productList.postValue(constantRepository.getProductList("%%"))
            _customsCodeList.postValue(constantRepository.getCustomsCodeList())
        }
        runBlocking(Dispatchers.IO) {
            warehouseId = dataStoreManager.warehouseId.first()
        }
        viewModelScope.launch {
            val survey = incomeRepository.getSurvey()

            val steps = if (warehouseId != 0L) {
                survey.steps.drop(1)
            } else {
                survey.steps
            }
            val questions: List<QuestionState> = steps.mapIndexed { index, question ->
                val showPrevious = index > 0
                val showDone = index == steps.size - 1
                QuestionState(
                    question = question,
                    questionIndex = index,
                    totalQuestionsCount = steps.size,
                    showPrevious = showPrevious,
                    showDone = showDone
                )
            }
            surveyInitialState = SurveyState.Questions(survey.title, questions)
            _uiState.value = surveyInitialState
        }
    }

    fun computeResult(surveyQuestions: SurveyState.Questions) {
        val answers = surveyQuestions.questionsState.mapNotNull { it.answer }
        val result = incomeRepository.getIncomeResult(answers)
        _uiState.value = SurveyState.Result(surveyQuestions.surveyTitle, result)
    }

    fun getNewClients(code: String) = viewModelScope.launch {
        _clientList.postValue(constantRepository.getClientList("%$code%"))
    }
//        return runBlocking(Dispatchers.IO) {
//            constantRepository.getClientList("%$code%")
//        }
//    }
    fun getNewProviders(code: String) = viewModelScope.launch {
        _providerList.postValue(constantRepository.getProviderList("%$code%"))
    }

    fun getNewProducts(title: String) = viewModelScope.launch {
        _productList.postValue(constantRepository.getProductList("%$title%"))
    }

    fun setResult(surveyQuestions: SurveyState.Questions) {
        _result.value = surveyQuestions.questionsState.mapNotNull { it.answer }
    }

    fun postIncomeCargo() = viewModelScope.launch {
        _isLoading.value = true
        _incomeCargoResult.postValue(incomeRepository.postIncomeCargo(result.value!!))
    }

    private fun getLatestQuestionId(): Int? {
        val latestState = _uiState.value
        if (latestState != null && latestState is SurveyState.Questions) {
            return latestState.questionsState[latestState.currentQuestionIndex].question.id
        }
        return null
    }
}
