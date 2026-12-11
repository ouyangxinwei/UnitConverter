package com.ouyangxinwei.unitconverter.domain.validator

import com.ouyangxinwei.unitconverter.domain.converter.ConversionException
import java.math.BigDecimal
import java.util.Locale

/**
 * Parses decimal input using the active locale's decimal separator.
 *
 * Grouping separators are intentionally rejected to avoid ambiguous input such
 * as "1,234" (decimal in some locales, thousands grouping in others).
 */
object ConversionInputParser {
    private const val MAX_INPUT_LENGTH = 64
    private const val MAX_ABS_EXPONENT = 1000

    private val decimalPattern =
        Regex("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?")
    private val incompleteMantissaPattern = Regex("[+-]?\\.")
    private val incompleteExponentPattern =
        Regex("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)[eE][+-]?")

    fun parse(input: String, locale: Locale = Locale.getDefault()): BigDecimal {
        val normalizedInput = input.trim()
        if (normalizedInput.isEmpty() || normalizedInput.length > MAX_INPUT_LENGTH) {
            invalidInput()
        }

        val symbols = java.text.DecimalFormatSymbols.getInstance(locale)
        val decimalSeparator = symbols.decimalSeparator
        val groupingSeparator = symbols.groupingSeparator
        if (groupingSeparator != decimalSeparator && normalizedInput.contains(groupingSeparator)) {
            invalidInput()
        }

        val normalized = if (decimalSeparator == '.') {
            normalizedInput
        } else {
            normalizedInput.replace(decimalSeparator, '.')
        }

        if (normalized == "+" || normalized == "-" ||
            incompleteMantissaPattern.matches(normalized) ||
            incompleteExponentPattern.matches(normalized)
        ) {
            incompleteInput()
        }
        if (!decimalPattern.matches(normalized)) invalidInput()

        val exponentText = Regex("[eE]([+-]?[0-9]+)$")
            .find(normalized)?.groupValues?.get(1)
        if (exponentText != null) {
            val exponent = exponentText.toIntOrNull() ?: invalidInput()
            if (kotlin.math.abs(exponent.toLong()) > MAX_ABS_EXPONENT) invalidInput()
        }

        return try {
            BigDecimal(normalized)
        } catch (exception: NumberFormatException) {
            invalidInput()
        }
    }

    private fun incompleteInput(): Nothing = throw ConversionException(
        ConversionException.Code.INCOMPLETE_INPUT,
        "Continue entering the number."
    )

    private fun invalidInput(): Nothing = throw ConversionException(
        ConversionException.Code.INVALID_INPUT,
        "Enter a valid number."
    )
}