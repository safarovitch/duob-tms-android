package tj.abad.duobtms.ui.income.income

import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.hilt.navigation.compose.hiltViewModel

@ExperimentalComposeUiApi
@Composable
fun IncomePage(
    viewModel: IncomeViewModel,
    onBackPressed: () -> Unit,
    openSheet: () -> Unit
) {
    viewModel.uiState.observeAsState().value?.let { surveyState ->
        when (surveyState) {
            is SurveyState.Questions -> SurveyQuestionsScreen(
                questions = surveyState,
                onDonePressed = {
                    viewModel.setResult(surveyState)
                    viewModel.postIncomeCargo()
                    viewModel.computeResult(surveyState)
                                },
                onBackPressed = { onBackPressed() },
                viewModel = hiltViewModel()
            )
            is SurveyState.Result -> IncomeResultScreen(
                incomeViewModel = viewModel,
                btPrinterViewModel = hiltViewModel(),
                result = surveyState,
                onBackPressed = onBackPressed,
                openSheet = openSheet
            )
        }
    }
}