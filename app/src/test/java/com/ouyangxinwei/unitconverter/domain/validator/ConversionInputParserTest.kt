package com.ouyangxinwei.unitconverter.domain.validator

import com.ouyangxinwei.unitconverter.domain.converter.ConversionException
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ConversionInputParserTest {
    @Test fun parsesIntegerAndDecimal() {
        assertEquals(BigDecimal("12"), ConversionInputParser.parse("12"))
        assertEquals(BigDecimal("12.50"), ConversionInputParser.parse("12.50"))
    }
    @Test fun trimsWhitespaceAndParsesSign() {
        assertEquals(BigDecimal("-3.25"), ConversionInputParser.parse("  -3.25  "))
    }
    @Test fun parsesScientificNotation() {
        assertEquals(BigDecimal("1E+3"), ConversionInputParser.parse("1e3"))
    }
    @Test fun rejectsEmptyInput() {
        assertInvalid("")
        assertInvalid("   ")
    }
    @Test fun rejectsMalformedAndCommaDecimalInput() {
        listOf("1.2.3", "1,25", "--1", "abc").forEach(::assertInvalid)
    }
    private fun assertInvalid(input: String) {
        val error = assertThrows(ConversionException::class.java) {
            ConversionInputParser.parse(input)
        }
        assertEquals(ConversionException.Code.INVALID_INPUT, error.code)
    }
}
