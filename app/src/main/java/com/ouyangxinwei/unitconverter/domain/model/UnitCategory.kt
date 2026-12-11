package com.ouyangxinwei.unitconverter.domain.model

/**
 * Supported unit categories for the initial V1.0 catalog.
 *
 * [baseUnitId] identifies the canonical unit used by the conversion engine.
 * Display names are resource keys so the domain model does not depend on Android resources.
 */
enum class UnitCategory(
    val id: String,
    val displayNameKey: String,
    val baseUnitId: String
) {
    LENGTH(
        id = "length",
        displayNameKey = "category.length",
        baseUnitId = "meter"
    ),
    WEIGHT(
        id = "weight",
        displayNameKey = "category.weight",
        baseUnitId = "kilogram"
    ),
    AREA(
        id = "area",
        displayNameKey = "category.area",
        baseUnitId = "square_meter"
    ),
    TEMPERATURE(
        id = "temperature",
        displayNameKey = "category.temperature",
        baseUnitId = "kelvin"
    )
}
