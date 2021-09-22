package tj.abad.duobtms.ui.income.survey

import androidx.annotation.StringRes
import tj.abad.duobtms.data.remote.model.*

data class SurveyResult(
    val library: String,
    @StringRes val result: Int,
    @StringRes val description: Int
)

data class Survey(
    val title: String,
    val steps: List<Question>
)

data class Question(
    val id: Int,
    val questionText: String,
    val description: String? = null
)

sealed class PossibleAnswer {
    data class WarehousePA(val options: List<Warehouse>) : PossibleAnswer()
    data class ClientPA(val options: List<Client>) : PossibleAnswer()
    data class ProviderPA(val options: List<Provider>) : PossibleAnswer()
    data class CargoTypePA(val options: List<CargoType>) : PossibleAnswer()
    data class TariffPA(val options: List<Tariff>) : PossibleAnswer()
    data class ProductPA(val options: List<Product>) : PossibleAnswer()
    data class CustomsCodePA(val options: List<CustomsCode>) : PossibleAnswer()
    data class CalculationPA(val calcType: CargoCalculationModel) : PossibleAnswer()
    data class DimensionsPA(
        val cWeight: String,
        val cLength: Double,
        val cWidth: Double,
        val cHeight: Double,
        val amount: Double,
        val groupCargo: Boolean = false,
    ) : PossibleAnswer()
}

sealed class Answer<T : PossibleAnswer> {
    data class WarehouseAnswer(val answer: Warehouse) : Answer<PossibleAnswer.WarehousePA>()
    data class ClientAnswer(val answer: Client) : Answer<PossibleAnswer.ClientPA>()
    data class ProviderAnswer(val answer: Provider) : Answer<PossibleAnswer.ProviderPA>()
    data class CargoTypeAnswer(val answer: CargoType) : Answer<PossibleAnswer.CargoTypePA>()
    data class TariffAnswer(val answer: Tariff) : Answer<PossibleAnswer.TariffPA>()
    data class ProductAnswer(val answer: Product) : Answer<PossibleAnswer.ProductPA>()
    data class CustomsCodeAnswer(val answer: CustomsCode) : Answer<PossibleAnswer.CustomsCodePA>()
    data class Dimensions(val answer: CargoDimensionsModel) : Answer<PossibleAnswer.DimensionsPA>()
    data class Calculations(val answer: CargoCalculationModel) : Answer<PossibleAnswer.CalculationPA>()
}