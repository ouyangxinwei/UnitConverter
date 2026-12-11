package com.ouyangxinwei.unitconverter.domain.converter

import com.ouyangxinwei.unitconverter.data.units.UnitCatalog
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ConversionEngineTest {
    @Test fun convertsMetersToCentimeters() = assertDecimal("100", "1", "meter", "centimeter")
    @Test fun convertsInchesToCentimeters() = assertDecimal("2.54", "1", "inch", "centimeter")
    @Test fun convertsCentimetersBackToMeters() = assertDecimal("1", "100", "centimeter", "meter")
    @Test fun convertsKilogramsToGrams() = assertDecimal("1000", "1", "kilogram", "gram")
    @Test fun convertsHectaresToSquareMeters() = assertDecimal("10000", "1", "hectare", "square_meter")
    @Test fun convertsCelsiusToFahrenheit() = assertDecimal("32", "0", "celsius", "fahrenheit")
    @Test fun convertsCelsiusToKelvin() = assertDecimal("273.15", "0", "celsius", "kelvin")
    @Test fun convertsFahrenheitBackToCelsius() = assertDecimal("0", "32", "fahrenheit", "celsius")
    @Test fun acceptsAbsoluteZero() = assertDecimal("0", "-273.15", "celsius", "kelvin")

    @Test fun rejectsTemperatureBelowAbsoluteZero() {
        val error = assertThrows(ConversionException::class.java) {
            ConversionEngine.convert(BigDecimal("-273.16"), unit("celsius"), unit("kelvin"))
        }
        assertEquals(ConversionException.Code.INVALID_TEMPERATURE, error.code)
    }

    @Test fun rejectsDifferentCategories() {
        val error = assertThrows(ConversionException::class.java) {
            ConversionEngine.convert(BigDecimal.ONE, unit("meter"), unit("gram"))
        }
        assertEquals(ConversionException.Code.UNIT_CATEGORY_MISMATCH, error.code)
    }

    private fun assertDecimal(expected: String, input: String, source: String, target: String) {
        val result = ConversionEngine.convert(BigDecimal(input), unit(source), unit(target)).value
        assertEquals(0, BigDecimal(expected).compareTo(result))
    }

    private fun unit(id: String) = requireNotNull(UnitCatalog.findById(id))
}
