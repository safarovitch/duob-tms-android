package tj.abad.duobtms.utils

import tj.abad.duobtms.data.remote.model.CargoCalculationModel
import tj.abad.duobtms.data.remote.model.CargoDimensionsModel
import tj.abad.duobtms.data.remote.model.CargoType
import tj.abad.duobtms.data.remote.model.Tariff
import java.math.RoundingMode

fun getCargoCalculations(
    cargoType: CargoType,
    tariff: Tariff,
    calcType: String,
    dimensions: CargoDimensionsModel,
    manualPrice: Double
): CargoCalculationModel {
    return when (calcType) {
        "calculationRateWeight" -> getCalculationRateWeight(cargoType, tariff, calcType, dimensions)
        "negotiatedPrice" -> getCalculationNegotiatedPrice(calcType, tariff, dimensions)
        "manualPrice" -> getCalculationManualPrice(calcType, manualPrice, dimensions)
        else -> getCalculationRateWeight(cargoType, tariff, calcType, dimensions)
    }
}

fun getCalculationRateWeight(
    cargoType: CargoType,
    tariff: Tariff,
    calcType: String,
    dimensions: CargoDimensionsModel
): CargoCalculationModel {
    val weight =
        if (dimensions.groupCargo) dimensions.cWeight.toDouble() else dimensions.cWeight.toDouble() * dimensions.quantity.toInt()
    val volumeOne =
        dimensions.cWidth.toDouble() * dimensions.cLength.toDouble() * dimensions.cHeight.toDouble()
    val volume = if (dimensions.groupCargo) volumeOne else volumeOne * dimensions.quantity.toInt()
    val discount = if (cargoType.discount) {
        when ((weight / volume).toInt()) {
            in 0..tariff.bottomMassInCube.toInt() -> tariff.bottomDiscount
            in tariff.bottomMassInCube.toInt()..tariff.middleMassInCube.toInt() -> tariff.middleDiscount
            else -> 0.0
        }
    } else 0.0

    val range = when ((weight / volume).toInt()) {
        in 0..tariff.bottomMassInCube.toInt() -> "bottom"
        in tariff.bottomMassInCube.toInt()..tariff.middleMassInCube.toInt() -> "middle"
        in tariff.middleMassInCube.toInt()..tariff.topMassInCube.toInt() -> ""
        else -> "top"
    }

    val plusWeight = when (range) {
        "top" -> weight - tariff.topMassInCube * volume
        else -> 0.0
    }

    val sum = volume * (tariff.cubedPrice - discount) + plusWeight * tariff.kgPrice
    val sumWithoutDiscount = volume * tariff.cubedPrice + plusWeight * tariff.kgPrice

    val priceW = sum / weight
    val priceV = sum / volume

    return if (plusWeight > 0.0 && cargoType.negotiatedPrice)
        getCalculationNegotiatedPrice(
            "negotiatedPrice",
            tariff, dimensions
        )
    else
        CargoCalculationModel(
        typeCalculation = calcType,
        volume = volumeOne,
        priceOne = priceW.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        priceOneVolume = priceV.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        totalWeight = weight.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        totalVolume = volume.toBigDecimal().setScale(3, RoundingMode.HALF_EVEN).toDouble(),
        totalPrice = sum.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        discount = (sumWithoutDiscount - sum).toBigDecimal().setScale(2, RoundingMode.HALF_EVEN)
            .toDouble()
    )
}

fun getCalculationNegotiatedPrice(
    calcType: String,
    tariff: Tariff,
    dimensions: CargoDimensionsModel
): CargoCalculationModel {
    val weight =
        if (dimensions.groupCargo) dimensions.cWeight.toDouble() else dimensions.cWeight.toDouble() * dimensions.quantity.toInt()
    val volumeOne =
        dimensions.cWidth.toDouble() * dimensions.cLength.toDouble() * dimensions.cHeight.toDouble()
    val volume = if (dimensions.groupCargo) volumeOne else volumeOne * dimensions.quantity.toInt()
    val sum = weight * tariff.kgNegotiatedPrice
    val priceW = sum / weight
    val priceV = sum / volume
    return CargoCalculationModel(
        typeCalculation = calcType,
        volume = volumeOne,
        priceOne = priceW.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        priceOneVolume = priceV.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        totalWeight = weight.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        totalVolume = volume.toBigDecimal().setScale(3, RoundingMode.HALF_EVEN).toDouble(),
        totalPrice = sum.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        discount = 0.0
    )
}

fun getCalculationManualPrice(
    calcType: String,
    manualPrice: Double,
    dimensions: CargoDimensionsModel
): CargoCalculationModel {
    val weight =
        if (dimensions.groupCargo) dimensions.cWeight.toDouble() else dimensions.cWeight.toDouble() * dimensions.quantity.toInt()
    val volumeOne =
        dimensions.cWidth.toDouble() * dimensions.cLength.toDouble() * dimensions.cHeight.toDouble()
    val volume = if (dimensions.groupCargo) volumeOne else volumeOne * dimensions.quantity.toInt()
    val sum = weight * manualPrice
    val priceW = sum / weight
    val priceV = sum / volume
    return CargoCalculationModel(
        typeCalculation = calcType,
        volume = volumeOne,
        priceOne = priceW.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        priceOneVolume = priceV.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        totalWeight = weight.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        totalVolume = volume.toBigDecimal().setScale(3, RoundingMode.HALF_EVEN).toDouble(),
        totalPrice = sum.toBigDecimal().setScale(2, RoundingMode.HALF_EVEN).toDouble(),
        discount = 0.0
    )
}