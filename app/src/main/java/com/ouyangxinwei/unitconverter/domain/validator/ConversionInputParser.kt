package com.ouyangxinwei.unitconverter.domain.validator

import com.ouyangxinwei.unitconverter.domain.converter.ConversionException
import java.math.BigDecimal

/**
 * Parses a user-entered decimal without depending on Android or the device locale.
 * The input contract uses a dot as the decimal separator; localized input mapping
 * can be added in the presentation layer later.
 */
object ConversionInputParser {

    private val decimalPattern =
        Regex("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?")

    fun parse(input: String): BigDecimal {
        val normalized = input.trim()
        if (normalized.isEmpty() || !decimalPattern.matches(normalized)) {
            throw ConversionException(
                ConversionException.Code.INVALID_INPUT,
                "Enter a valid number."
            )
        }

        return try {
            BigDecimal(normalized)
        } catch (exception: NumberFormatException) {
            throw ConversionException(
                ConversionException.Code.INVALID_INPUT,
                "Enter a valid number."
            )
        }
    }
}
