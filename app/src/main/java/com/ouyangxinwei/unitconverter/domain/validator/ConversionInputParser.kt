package com.ouyangxinwei.unitconverter.domain.validator

import com.ouyangxinwei.unitconverter.domain.converter.ConversionException
import java.math.BigDecimal
import java.util.Locale

/**
 * Parses decimal input using the active locale's decimal separator.
 *
 * Grouping separators are intentionally not accepted in input because they are
 * ambiguous across locales (for example, "1,234"). Display formatting may group
 * large numbers independently.
 */
object ConversionInputParser {
    private const val MAX_INPUT_LENGTH = 64
    private const val MAX_ABS_EXPONENT = 1000

    private val decimalPattern =
        Regex("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?")

    fun parse(input: String, locale: Locale = Locale.US): BigDecimal {
        val normalizedInput = input.trim()
        if (normalizedInput.isEmpty() || normalizedInput.length > MAX_INPUT_LENGTH) {
            invalidInput()
        }

        val decimalSeparator = java.text.DecimalFormatSymbols.getInstance(locale).decimalSeparator
        val normalized = when {
            decimalSeparator == '.' -> normalizedInput
            normalizedInput.contains(decimalSeparator) && normalizedInput.contains('.') -> invalidInput()
            normalizedInput.contains(decimalSeparator) ->
                normalizedInput.replace(decimalSeparator, '.')
            else -> normalizedInput
        }

        if (!decimalPattern.matches(normalized)) invalidInput()

        val exponent = Regex("[eE]([+-]?[0-9]+)$")
            .find(normalized)?.groupValues?.get(1)?.toIntOrNull()
        if (exponent != null && kotlin.math.abs(exponent.toLong()) > MAX_ABS_EXPONENT) {
            invalidInput()
        }

        return try {
            BigDecimal(normalized)
        } catch (exception: NumberFormatException) {
            invalidInput()
        }
    }

    private fun invalidInput(): Nothing = throw ConversionException(
        ConversionException.Code.INVALID_INPUT,
        "Enter a valid number."
    )
}
