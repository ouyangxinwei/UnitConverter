package com.ouyangxinwei.unitconverter.domain.model

/**
 * Stable definition of a unit supported by the converter.
 *
 * Localized labels are resolved by the presentation layer using [displayNameKey].
 * Unit IDs are stable identifiers and must never depend on translated text.
 */
data class UnitDefinition(
    val id: String,
    val category: UnitCategory,
    val symbol: String,
    val displayNameKey: String,
    val conversion: ConversionDefinition
) {
    init {
        require(id.isNotBlank()) { "Unit ID must not be blank." }
        require(symbol.isNotBlank()) { "Unit symbol must not be blank." }
        require(displayNameKey.isNotBlank()) { "Display name key must not be blank." }
    }
}

/**
 * Describes how a unit relates to its category's canonical base unit.
 *
 * Linear units use a multiplicative factor. Temperature units use an explicit
 * scale because their conversions include offsets as well as multipliers.
 */
sealed interface ConversionDefinition {

    data class Linear(
        val factorToBase: Double
    ) : ConversionDefinition {
        init {
            require(factorToBase.isFinite() && factorToBase > 0.0) {
                "Linear conversion factor must be finite and greater than zero."
            }
        }
    }

    data class Temperature(
        val scale: TemperatureScale
    ) : ConversionDefinition
}

enum class TemperatureScale {
    CELSIUS,
    FAHRENHEIT,
    KELVIN
}
