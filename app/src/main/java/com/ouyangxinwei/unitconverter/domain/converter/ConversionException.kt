package com.ouyangxinwei.unitconverter.domain.converter

/**
 * A predictable domain-level conversion failure.
 * The presentation layer may map [code] to a localized message.
 */
class ConversionException(
    val code: Code,
    message: String
) : IllegalArgumentException(message) {
    enum class Code {
        INCOMPLETE_INPUT,
        INVALID_INPUT,
        UNIT_CATEGORY_MISMATCH,
        INVALID_TEMPERATURE,
        INVALID_CONVERSION_DEFINITION
    }
}