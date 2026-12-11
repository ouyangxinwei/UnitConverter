package com.ouyangxinwei.unitconverter.domain.converter

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Converts raw numeric results into display strings.
 *
 * Calculations retain DECIMAL128 precision; only the displayed value is rounded.
 * Trailing fractional zeros are omitted.
 */
class ConversionFormatter(
    private val maxFractionDigits: Int = DEFAULT_MAX_FRACTION_DIGITS,
    private val locale: Locale = Locale.getDefault()
) {
    init {
        require(maxFractionDigits >= 0) {
            "Maximum fraction digits cannot be negative."
        }
    }

    fun format(value: BigDecimal): String {
        val rounded = value.setScale(maxFractionDigits, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .let { if (it.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else it }

        val pattern = if (maxFractionDigits == 0) "#,##0" else
            "#,##0." + "#".repeat(maxFractionDigits)
        return DecimalFormat(
            pattern,
            DecimalFormatSymbols.getInstance(locale)
        ).apply {
            roundingMode = RoundingMode.HALF_UP
            isGroupingUsed = true
            maximumFractionDigits = maxFractionDigits
            minimumFractionDigits = 0
        }.format(rounded)
    }

    companion object {
        const val DEFAULT_MAX_FRACTION_DIGITS = 8
    }
}
