package tj.abad.duobtms.ui.income.survey

import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.navigation.compose.hiltViewModel
import timber.log.Timber
import tj.abad.duobtms.ui.income.list.IncomeListViewModel

@Composable
fun IncomePage(
    viewModel: IncomeViewModel,
    onBackPressed: () -> Unit
) {
    viewModel.uiState.observeAsState().value?.let { surveyState ->
        when (surveyState) {
            is SurveyState.Questions -> SurveyQuestionsScreen(
                questions = surveyState,
                onDonePressed = {
                    viewModel.setResult(surveyState)
                    viewModel.postIncomeCargo()
//                    viewModel.computeResult(surveyState)
                                },
                onBackPressed = { onBackPressed() },
                viewModel = hiltViewModel()
            )
            is SurveyState.Result -> SurveyResultScreen(
                result = surveyState,
                onDonePressed = {
                    Timber.d("IT'S DOOOONE!")
                }
            )
        }
    }
}