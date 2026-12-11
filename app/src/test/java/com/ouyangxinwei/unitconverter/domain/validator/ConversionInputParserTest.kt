package com.ouyangxinwei.unitconverter.domain.validator

import com.ouyangxinwei.unitconverter.domain.converter.ConversionException
import java.math.BigDecimal
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ConversionInputParserTest {
    @Test fun parsesIntegerAndDecimal() {
        assertEquals(BigDecimal("12"), ConversionInputParser.parse("12", Locale.US))
        assertEquals(BigDecimal("12.50"), ConversionInputParser.parse("12.50", Locale.US))
    }

    @Test fun trimsWhitespaceAndParsesSign() {
        assertEquals(BigDecimal("-3.25"), ConversionInputParser.parse("  -3.25  ", Locale.US))
    }

    @Test fun parsesScientificNotationWithinBounds() {
        assertEquals(BigDecimal("1E+3"), ConversionInputParser.parse("1e3", Locale.US))
        assertInvalid("1e1001")
        assertInvalid("1e-1001")
    }

    @Test fun parsesLocaleDecimalSeparator() {
        assertEquals(BigDecimal("12.5"), ConversionInputParser.parse("12,5", Locale.GERMANY))
        assertEquals(BigDecimal("12.5"), ConversionInputParser.parse("12.5", Locale.US))
    }

    @Test fun identifiesIntermediateInputStates() {
        listOf("-", "+", ".", "-.", "+.", "1e", "1e+", "1e-").forEach {
            val error = assertThrows(ConversionException::class.java) {
                ConversionInputParser.parse(it, Locale.US)
            }
            assertEquals(ConversionException.Code.INCOMPLETE_INPUT, error.code)
        }
        val commaDecimal = assertThrows(ConversionException::class.java) {
            ConversionInputParser.parse("-,", Locale.GERMANY)
        }
        assertEquals(ConversionException.Code.INCOMPLETE_INPUT, commaDecimal.code)
    }

    @Test fun rejectsAmbiguousGroupingSeparators() {
        assertInvalid("1,234", Locale.US)
        assertInvalid("1.234", Locale.GERMANY)
    }

    @Test fun rejectsEmptyMalformedAndOverlongInput() {
        listOf("", "   ", "1.2.3", "--1", "abc", "9".repeat(65)).forEach {
            assertInvalid(it)
        }
    }

    private fun assertInvalid(input: String, locale: Locale = Locale.US) {
        val error = assertThrows(ConversionException::class.java) {
            ConversionInputParser.parse(input, locale)
        }
        assertEquals(ConversionException.Code.INVALID_INPUT, error.code)
    }
}