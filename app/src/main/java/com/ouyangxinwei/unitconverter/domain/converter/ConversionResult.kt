package com.ouyangxinwei.unitconverter.domain.converter

import com.ouyangxinwei.unitconverter.domain.model.UnitDefinition
import java.math.BigDecimal

/**
 * Raw calculation output. Formatting and rounding for display are deliberately
 * handled by [ConversionFormatter], not by the conversion engine.
 */
data class ConversionResult(
    val inputValue: BigDecimal,
    val sourceUnit: UnitDefinition,
    val targetUnit: UnitDefinition,
    val value: BigDecimal
)
