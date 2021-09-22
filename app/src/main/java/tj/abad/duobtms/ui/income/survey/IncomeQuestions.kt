package tj.abad.duobtms.ui.income.survey

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import timber.log.Timber
import tj.abad.duobtms.data.remote.model.CargoDimensionsModel
import tj.abad.duobtms.data.remote.model.Warehouse
import tj.abad.duobtms.ui.income.survey.questions.*

@Composable
fun Question(
    question: Question,
    answer: Answer<*>?,
    onAnswer: (Answer<*>) -> Unit,
    modifier: Modifier = Modifier
) {
    QuestionContent(question, answer, onAnswer, modifier)
}

@Composable
private fun QuestionContent(
    question: Question,
    answer: Answer<*>?,
    onAnswer: (Answer<*>) -> Unit,
    modifier: Modifier = Modifier,
//    viewModel: SurveyViewModel
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(32.dp))
            QuestionTitle(question.questionText)
            Spacer(modifier = Modifier.height(24.dp))
            if (question.description != null) {
                CompositionLocalProvider(LocalContentAlpha provides ContentAlpha.medium) {
                    Text(
                        text = question.description,
                        style = MaterialTheme.typography.caption,
                        modifier = Modifier
                            .fillParentMaxWidth()
                            .padding(bottom = 18.dp, start = 8.dp, end = 8.dp)
                    )
                }
            }
            when (question.id) {
                1 -> SingleChoiceWarehouse(
                    answer = answer as Answer.WarehouseAnswer?,
                    onAnswerSelected = { answer -> onAnswer(Answer.WarehouseAnswer(answer)) },
                    modifier = Modifier.fillParentMaxWidth(),
                    viewModel = hiltViewModel()
                )
                2 -> SingleChoiceClient(
                    answer = answer as Answer.ClientAnswer?,
                    onAnswerSelected = { answer -> onAnswer(Answer.ClientAnswer(answer)) },
                    modifier = Modifier.fillParentMaxWidth(),
                    viewModel = hiltViewModel()
                )
                3 -> SingleChoiceProvider(
                    answer = answer as Answer.ProviderAnswer?,
                    onAnswerSelected = { answer -> onAnswer(Answer.ProviderAnswer(answer)) },
                    modifier = Modifier.fillParentMaxWidth(),
                    viewModel = hiltViewModel()
                )
                4 -> SingleChoiceCargoType(
                    answer = answer as Answer.CargoTypeAnswer?,
                    onAnswerSelected = { answer -> onAnswer(Answer.CargoTypeAnswer(answer)) },
                    modifier = Modifier.fillParentMaxWidth(),
                    viewModel = hiltViewModel()
                )
                5 -> SingleChoiceTariff(
                    answer = answer as Answer.TariffAnswer?,
                    onAnswerSelected = { answer -> onAnswer(Answer.TariffAnswer(answer)) },
                    modifier = Modifier.fillParentMaxWidth(),
                    viewModel = hiltViewModel()
                )
                6 -> SingleChoiceProduct(
                    answer = answer as Answer.ProductAnswer?,
                    onAnswerSelected = { answer -> onAnswer(Answer.ProductAnswer(answer)) },
                    modifier = Modifier.fillParentMaxWidth(),
                    viewModel = hiltViewModel()
                )
                7 -> SingleChoiceCustomsCode(
                    answer = answer as Answer.CustomsCodeAnswer?,
                    onAnswerSelected = { answer -> onAnswer(Answer.CustomsCodeAnswer(answer)) },
                    modifier = Modifier.fillParentMaxWidth(),
                    viewModel = hiltViewModel()
                )
                8 -> CargoDimensions(
                    answer = answer as Answer.Dimensions?
                        ?: Answer.Dimensions(answer = CargoDimensionsModel()),
                    onAnswerSelected = { answer -> onAnswer(Answer.Dimensions(answer)) },
                    modifier = Modifier
                        .fillParentMaxWidth()
//                        .pointerInput(Unit) {
//                            detectTapGestures(onTap = {
//                                focusMng.clearFocus()
//                            })
//                        }
                )
                9 -> CargoCalculation(
                    answer = answer as Answer.Calculations?,
                    onAnswerSelected = { answer -> onAnswer(Answer.Calculations(answer)) },
                    modifier = Modifier
                        .fillParentMaxWidth(),
//                        .pointerInput(Unit) {
//                            detectTapGestures(onTap = {
//                                focusMng.clearFocus()
//                            })
//                        },
                    viewModel = hiltViewModel()
                )
            }
        }
    }
}

@Composable
private fun QuestionTitle(title: String) {
    val backgroundColor = if (MaterialTheme.colors.isLight) {
        MaterialTheme.colors.onSurface.copy(alpha = 0.04f)
    } else {
        MaterialTheme.colors.onSurface.copy(alpha = 0.06f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = backgroundColor,
                shape = MaterialTheme.shapes.small
            )
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.subtitle1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp)
        )
    }
}