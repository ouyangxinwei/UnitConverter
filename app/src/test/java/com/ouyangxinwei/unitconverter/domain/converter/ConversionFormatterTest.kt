package com.ouyangxinwei.unitconverter.domain.converter

import java.math.BigDecimal
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class ConversionFormatterTest {
    @Test fun removesTrailingZeros() {
        assertEquals("100", ConversionFormatter(locale = Locale.US).format(BigDecimal("100.0000")))
    }
    @Test fun roundsHalfUp() {
        assertEquals("1.2346", ConversionFormatter(4, Locale.US).format(BigDecimal("1.23456")))
    }
    @Test fun normalizesNegativeZero() {
        assertEquals("0", ConversionFormatter(locale = Locale.US).format(BigDecimal("-0.000000001")))
    }
    @Test fun formatsUsingLocaleSymbols() {
        assertEquals("1,234.5", ConversionFormatter(locale = Locale.US).format(BigDecimal("1234.5")))
        assertEquals("1.234,5", ConversionFormatter(locale = Locale.GERMANY).format(BigDecimal("1234.5")))
    }
    @Test fun formatsVeryLargeValuesWithoutScientificNotation() {
        val value = BigDecimal("1000000000000000000000")
        assertEquals(
            "1,000,000,000,000,000,000,000",
            ConversionFormatter(locale = Locale.US).format(value)
        )
    }
}