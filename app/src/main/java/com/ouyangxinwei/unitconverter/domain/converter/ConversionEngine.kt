package com.ouyangxinwei.unitconverter.domain.converter

import com.ouyangxinwei.unitconverter.domain.model.ConversionDefinition
import com.ouyangxinwei.unitconverter.domain.model.TemperatureScale
import com.ouyangxinwei.unitconverter.domain.model.UnitDefinition
import java.math.BigDecimal
import java.math.MathContext

/**
 * Android-independent conversion engine.
 *
 * Linear units are converted through their category's canonical base unit.
 * Temperature is converted through Kelvin so offset-based scales are handled
 * correctly. Intermediate arithmetic uses DECIMAL128 precision.
 */
object ConversionEngine {

    private val mathContext = MathContext.DECIMAL128
    private val absoluteZero = BigDecimal.ZERO
    private val fahrenheitOffset = BigDecimal("32")
    private val kelvinOffset = BigDecimal("273.15")
    private val fiveNinthsNumerator = BigDecimal("5")
    private val nineFifthsDenominator = BigDecimal("9")

    fun convert(
        value: BigDecimal,
        sourceUnit: UnitDefinition,
        targetUnit: UnitDefinition
    ): ConversionResult {
        if (sourceUnit.category != targetUnit.category) {
            throw ConversionException(
                ConversionException.Code.UNIT_CATEGORY_MISMATCH,
                "Cannot convert between different unit categories."
            )
        }

        val baseValue = when (val definition = sourceUnit.conversion) {
            is ConversionDefinition.Linear -> {
                val targetDefinition = targetUnit.conversion
                if (targetDefinition !is ConversionDefinition.Linear) {
                    invalidDefinition()
                }
                value.multiply(
                    BigDecimal.valueOf(definition.factorToBase),
                    mathContext
                )
            }
            is ConversionDefinition.Temperature -> toKelvin(value, definition.scale)
        }

        if (sourceUnit.category.id == "temperature" && baseValue < absoluteZero) {
            throw ConversionException(
                ConversionException.Code.INVALID_TEMPERATURE,
                "Temperature cannot be below absolute zero."
            )
        }

        // Preserve the exact input for identity conversions after validating
        // temperature boundaries; this avoids needless DECIMAL128 round-off.
        if (sourceUnit.id == targetUnit.id) {
            return ConversionResult(
                inputValue = value,
                sourceUnit = sourceUnit,
                targetUnit = targetUnit,
                value = value
            )
        }

        val converted = when (val definition = targetUnit.conversion) {
            is ConversionDefinition.Linear -> {
                if (sourceUnit.conversion !is ConversionDefinition.Linear) {
                    invalidDefinition()
                }
                baseValue.divide(
                    BigDecimal.valueOf(definition.factorToBase),
                    mathContext
                )
            }
            is ConversionDefinition.Temperature -> fromKelvin(baseValue, definition.scale)
        }

        return ConversionResult(
            inputValue = value,
            sourceUnit = sourceUnit,
            targetUnit = targetUnit,
            value = converted
        )
    }

    private fun toKelvin(value: BigDecimal, scale: TemperatureScale): BigDecimal =
        when (scale) {
            TemperatureScale.KELVIN -> value
            TemperatureScale.CELSIUS -> value.add(kelvinOffset, mathContext)
            TemperatureScale.FAHRENHEIT -> value
                .subtract(fahrenheitOffset, mathContext)
                .multiply(fiveNinthsNumerator, mathContext)
                .divide(nineFifthsDenominator, mathContext)
                .add(kelvinOffset, mathContext)
        }

    private fun fromKelvin(value: BigDecimal, scale: TemperatureScale): BigDecimal =
        when (scale) {
            TemperatureScale.KELVIN -> value
            TemperatureScale.CELSIUS -> value.subtract(kelvinOffset, mathContext)
            TemperatureScale.FAHRENHEIT -> value
                .subtract(kelvinOffset, mathContext)
                .multiply(BigDecimal("9"), mathContext)
                .divide(fiveNinthsNumerator, mathContext)
                .add(fahrenheitOffset, mathContext)
        }

    private fun invalidDefinition(): Nothing =
        throw ConversionException(
            ConversionException.Code.INVALID_CONVERSION_DEFINITION,
            "The selected units have incompatible conversion definitions."
        )
}
