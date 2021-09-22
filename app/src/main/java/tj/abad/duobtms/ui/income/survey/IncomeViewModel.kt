package tj.abad.duobtms.ui.income.survey

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber
import tj.abad.duobtms.BaseViewModel
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.model.*
import tj.abad.duobtms.data.repository.IncomeRepository
import javax.inject.Inject

@HiltViewModel
class IncomeViewModel @Inject constructor(
    private val incomeRepository: IncomeRepository,
    dataStoreManager: DataStoreManager
) : BaseViewModel(dataStoreManager) {

    private val _uiState = MutableLiveData<SurveyState>()
    val uiState: LiveData<SurveyState>
        get() = _uiState

    private val _result = MutableLiveData<List<Answer<*>>>()
    val result: LiveData<List<Answer<*>>>
        get() = _result

    private lateinit var surveyInitialState: SurveyState
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    val _moveToIncomeList = MutableLiveData(false)
    val moveToIncomeList: LiveData<Boolean> = _moveToIncomeList

    val _manualPriceEnabled = MutableLiveData<Boolean>()
    val manualPriceEnabled: LiveData<Boolean> = _manualPriceEnabled
    val _manualPrice = MutableLiveData<String>()
    val manualPrice: LiveData<String> = _manualPrice

    private val _warehouseList = MutableLiveData<List<Warehouse>>()
    val warehouseList: LiveData<List<Warehouse>> = _warehouseList

    private val _clientList = MutableLiveData<List<Client>>()
    val clientList: LiveData<List<Client>> = _clientList

    private val _providerList = MutableLiveData<List<Provider>>()
    val providerList: LiveData<List<Provider>> = _providerList

    private val _cargoTypeList = MutableLiveData<List<CargoType>>()
    val cargoTypeList: LiveData<List<CargoType>> = _cargoTypeList

    private val _tariffList = MutableLiveData<List<Tariff>>()
    val tariffList: LiveData<List<Tariff>> = _tariffList

    private val _productList = MutableLiveData<List<Product>>()
    val productList: LiveData<List<Product>> = _productList

    private val _customsCodeList = MutableLiveData<List<CustomsCode>>()
    val customsCodeList: LiveData<List<CustomsCode>> = _customsCodeList

    init {

        viewModelScope.launch {
//            getAllWarehousesFromDb()
            val survey = incomeRepository.getSurvey()


            // Create the default questions state based on the survey questions
            val questions: List<QuestionState> = survey.steps.mapIndexed { index, question ->
                val showPrevious = index > 0
                val showDone = index == survey.steps.size - 1
//                if (index == 0) {
//                    question.answer = PossibleAnswer.SingleChoice(warehouseList.value as List<BaseSingleChoiceType>)
//                }
                QuestionState(
                    question = question,
                    questionIndex = index,
                    totalQuestionsCount = survey.steps.size,
                    showPrevious = showPrevious,
                    showDone = showDone
                )
            }
            surveyInitialState = SurveyState.Questions(survey.title, questions)
            _uiState.value = surveyInitialState
        }
    }

    fun getAllWarehousesFromDb() {
        incomeRepository.getWarehouseListFromDB()
            .onEach { _warehouseList.postValue(it) }
            .flowOn(Dispatchers.IO)
            .catch { e -> e.printStackTrace() }
            .launchIn(viewModelScope)
    }

    fun getAllWarehouses() {
        incomeRepository.getWarehouseList()
            .flowOn(Dispatchers.IO)
            .onEach {
                _warehouseList.postValue(it.content)
            }
            .catch {
                    e ->
                e.printStackTrace()
            }
            .launchIn(viewModelScope)
    }

    fun getAllClients() {
        incomeRepository.getClientList()
            .flowOn(Dispatchers.IO)
            .onEach {
                _clientList.postValue(it.content)
            }
            .catch {
                    e ->
                e.printStackTrace()
            }
            .launchIn(viewModelScope)
    }

    fun getAllProviders() {
        incomeRepository.getProviderList()
            .flowOn(Dispatchers.IO)
            .onEach {
                _providerList.postValue(it.content)
            }
            .catch {
                    e ->
                e.printStackTrace()
            }
            .launchIn(viewModelScope)
    }

    fun getAllCargoTypes() {
        incomeRepository.getCargoTypesList()
            .flowOn(Dispatchers.IO)
            .onEach {
                _cargoTypeList.postValue(it.content)
            }
            .catch {
                    e ->
                e.printStackTrace()
            }
            .launchIn(viewModelScope)
    }

    fun getAllProducts() {
        incomeRepository.getProductList()
            .flowOn(Dispatchers.IO)
            .onEach {
                _productList.postValue(it)
            }
            .catch {
                    e ->
                e.printStackTrace()
            }
            .launchIn(viewModelScope)
    }

    fun getAllTariffs() {
        incomeRepository.getTariffList()
            .flowOn(Dispatchers.IO)
            .onEach {
                _tariffList.postValue(it.content)
            }
            .catch {
                    e ->
                e.printStackTrace()
            }
            .launchIn(viewModelScope)
    }

    fun getAllCustomsCodes() {
        incomeRepository.getCustomsCodeList()
            .flowOn(Dispatchers.IO)
            .onEach {
                _customsCodeList.postValue(it.content)
            }
            .catch {
                    e ->
                e.printStackTrace()
            }
            .launchIn(viewModelScope)
    }

    fun computeResult(surveyQuestions: SurveyState.Questions) {
        val answers = surveyQuestions.questionsState.mapNotNull { it.answer }
        val result = incomeRepository.getSurveyResult(answers)
        _uiState.value = SurveyState.Result(surveyQuestions.surveyTitle, result)
    }

    fun setResult(surveyQuestions: SurveyState.Questions) {
        _result.value = surveyQuestions.questionsState.mapNotNull { it.answer }
    }

    fun postIncomeCargo() {
        _isLoading.value = true
        incomeRepository.postIncomeCargo(result.value!!)
            .flowOn(Dispatchers.IO)
            .onEach {
                Timber.d("URAAAAAAAAAAA")
                _isLoading.value = false
                _moveToIncomeList.value = true
            }
            .catch {
                    e ->
                e.printStackTrace()
            }
            .launchIn(viewModelScope)
    }

//    fun onDatePicked(questionId: Int, pickerSelection: Long?) {
//        val selectedDate = Date().apply {
//            time = pickerSelection ?: getCurrentDate(questionId)
//        }
//        val formattedDate =
//            SimpleDateFormat(simpleDateFormatPattern, Locale.getDefault()).format(selectedDate)
//        updateStateWithActionResult(questionId, SurveyActionResult.Date(formattedDate))
//    }

//    fun getCurrentDate(questionId: Int): Long {
//        return getSelectedDate(questionId)
//    }
//
//    fun getUriToSaveImage(): Uri? {
//        uri = photoUriManager.buildNewUri()
//        return uri
//    }

//    fun onImageSaved() {
//        uri?.let { uri ->
//            getLatestQuestionId()?.let { questionId ->
//                updateStateWithActionResult(questionId, SurveyActionResult.Photo(uri))
//            }
//        }
//    }
//
//    // TODO: Ideally this should be stored in the database
//    fun doNotAskForPermissions() {
//        askForPermissions = false
//    }

//    private fun updateStateWithActionResult(questionId: Int, result: SurveyActionResult) {
//        val latestState = _uiState.value
//        if (latestState != null && latestState is SurveyState.Questions) {
//            val question =
//                latestState.questionsState.first { questionState ->
//                    questionState.question.id == questionId
//                }
//            question.answer = Answer.Action(result)
//            question.enableNext = true
//        }
//    }

    private fun getLatestQuestionId(): Int? {
        val latestState = _uiState.value
        if (latestState != null && latestState is SurveyState.Questions) {
            return latestState.questionsState[latestState.currentQuestionIndex].question.id
        }
        return null
    }

//    private fun getSelectedDate(questionId: Int): Long {
//        val latestState = _uiState.value
//        var ret = Date().time
//        if (latestState != null && latestState is SurveyState.Questions) {
//            val question =
//                latestState.questionsState.first { questionState ->
//                    questionState.question.id == questionId
//                }
//            val answer: Answer.Action? = question.answer as Answer.Action?
//            if (answer != null && answer.result is SurveyActionResult.Date) {
//                val formatter = SimpleDateFormat(simpleDateFormatPattern, Locale.ENGLISH)
//                val formatted = formatter.parse(answer.result.date)
//                if (formatted is Date)
//                    ret = formatted.time
//            }
//        }
//        return ret
//    }
}
