package com.ouyangxinwei.unitconverter.data.units

import com.ouyangxinwei.unitconverter.domain.model.ConversionDefinition
import com.ouyangxinwei.unitconverter.domain.model.TemperatureScale
import com.ouyangxinwei.unitconverter.domain.model.UnitCategory
import com.ouyangxinwei.unitconverter.domain.model.UnitDefinition

/**
 * Central source of unit metadata for V1.0.
 *
 * This catalog contains definitions only. Conversion calculations belong in
 * the domain conversion engine, not in this object or in presentation code.
 */
object UnitCatalog {

    val all: List<UnitDefinition> = listOf(
        // Length — canonical base unit: meter.
        linear("millimeter", UnitCategory.LENGTH, "mm", 0.001),
        linear("centimeter", UnitCategory.LENGTH, "cm", 0.01),
        linear("meter", UnitCategory.LENGTH, "m", 1.0),
        linear("kilometer", UnitCategory.LENGTH, "km", 1000.0),
        linear("inch", UnitCategory.LENGTH, "in", 0.0254),
        linear("foot", UnitCategory.LENGTH, "ft", 0.3048),
        linear("yard", UnitCategory.LENGTH, "yd", 0.9144),
        linear("mile", UnitCategory.LENGTH, "mi", 1609.344),

        // Weight / mass — canonical base unit: kilogram.
        linear("milligram", UnitCategory.WEIGHT, "mg", 0.000001),
        linear("gram", UnitCategory.WEIGHT, "g", 0.001),
        linear("kilogram", UnitCategory.WEIGHT, "kg", 1.0),
        linear("tonne", UnitCategory.WEIGHT, "t", 1000.0),
        linear("ounce", UnitCategory.WEIGHT, "oz", 0.028349523125),
        linear("pound", UnitCategory.WEIGHT, "lb", 0.45359237),

        // Area — canonical base unit: square meter.
        linear("square_centimeter", UnitCategory.AREA, "cm²", 0.0001),
        linear("square_meter", UnitCategory.AREA, "m²", 1.0),
        linear("hectare", UnitCategory.AREA, "ha", 10000.0),
        linear("square_kilometer", UnitCategory.AREA, "km²", 1000000.0),
        linear("square_foot", UnitCategory.AREA, "ft²", 0.09290304),
        linear("acre", UnitCategory.AREA, "ac", 4046.8564224),

        // Temperature — canonical base unit: kelvin.
        temperature("celsius", "°C", TemperatureScale.CELSIUS),
        temperature("fahrenheit", "°F", TemperatureScale.FAHRENHEIT),
        temperature("kelvin", "K", TemperatureScale.KELVIN)
    )

    private val unitsById: Map<String, UnitDefinition> = all.associateBy(UnitDefinition::id)

    init {
        require(unitsById.size == all.size) {
            "Unit IDs must be unique."
        }

        UnitCategory.entries.forEach { category ->
            require(unitsById[category.baseUnitId]?.category == category) {
                "Base unit '${category.baseUnitId}' must exist in category '${category.id}'."
            }
        }
    }

    fun forCategory(category: UnitCategory): List<UnitDefinition> =
        all.filter { it.category == category }

    fun findById(id: String): UnitDefinition? = unitsById[id]

    fun baseUnitFor(category: UnitCategory): UnitDefinition =
        checkNotNull(unitsById[category.baseUnitId]) {
            "Missing base unit '${category.baseUnitId}'."
        }

    private fun linear(
        id: String,
        category: UnitCategory,
        symbol: String,
        factorToBase: Double
    ) = UnitDefinition(
        id = id,
        category = category,
        symbol = symbol,
        displayNameKey = "unit.$id",
        conversion = ConversionDefinition.Linear(factorToBase)
    )

    private fun temperature(
        id: String,
        symbol: String,
        scale: TemperatureScale
    ) = UnitDefinition(
        id = id,
        category = UnitCategory.TEMPERATURE,
        symbol = symbol,
        displayNameKey = "unit.$id",
        conversion = ConversionDefinition.Temperature(scale)
    )
}
