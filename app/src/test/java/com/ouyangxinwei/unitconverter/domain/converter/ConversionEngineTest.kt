package com.ouyangxinwei.unitconverter.domain.converter

import com.ouyangxinwei.unitconverter.data.units.UnitCatalog
import com.ouyangxinwei.unitconverter.domain.model.UnitCategory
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
    @Test fun acceptsAbsoluteZeroInEveryTemperatureScale() {
        assertDecimal("0", "-273.15", "celsius", "kelvin")
        assertDecimal("-459.67", "-273.15", "celsius", "fahrenheit")
        assertDecimal("-273.15", "-459.67", "fahrenheit", "celsius")
        assertDecimal("0", "-459.67", "fahrenheit", "kelvin")
        assertDecimal("-273.15", "0", "kelvin", "celsius")
        assertDecimal("-459.67", "0", "kelvin", "fahrenheit")
    }
    @Test fun acceptsNegativeTemperaturesAboveAbsoluteZero() {
        assertDecimal("-40", "-40", "celsius", "fahrenheit")
        assertDecimal("-40", "-40", "fahrenheit", "celsius")
        assertDecimal("233.15", "-40", "celsius", "kelvin")
    }
    @Test fun supportsZeroAndNegativeLinearValues() {
        assertDecimal("0", "0", "meter", "centimeter")
        assertDecimal("-250", "-2.5", "meter", "centimeter")
    }

    @Test fun convertsEveryCatalogUnitToItself() {
        UnitCatalog.all.forEach { unit ->
            val input = if (unit.category == UnitCategory.TEMPERATURE) BigDecimal("300") else BigDecimal("123.456")
            val result = ConversionEngine.convert(input, unit, unit).value
            assertEquals("Identity conversion failed for ${unit.id}", 0, input.compareTo(result))
        }
    }

    @Test fun everySameCategoryPairRoundTrips() {
        UnitCatalog.all.groupBy { it.category }.values.forEach { categoryUnits ->
            categoryUnits.forEach { source ->
                val input = when (source.id) {
                    "celsius" -> BigDecimal("25")
                    "fahrenheit" -> BigDecimal("77")
                    "kelvin" -> BigDecimal("298.15")
                    else -> BigDecimal("123.456")
                }
                categoryUnits.forEach { target ->
                    val converted = ConversionEngine.convert(input, source, target).value
                    val roundTrip = ConversionEngine.convert(converted, target, source).value
                    val tolerance = input.abs().max(BigDecimal.ONE).scaleByPowerOfTen(-24)
                    val difference = roundTrip.subtract(input).abs()
                    assertEquals(
                        "Round-trip failed: ${source.id} -> ${target.id}",
                        true,
                        difference <= tolerance
                    )
                }
            }
        }
    }

    @Test fun rejectsTemperatureBelowAbsoluteZeroInEveryScale() {
        val belowAbsoluteZero = listOf(
            Triple("-273.16", "celsius", "kelvin"),
            Triple("-459.68", "fahrenheit", "kelvin"),
            Triple("-0.01", "kelvin", "celsius")
        )
        belowAbsoluteZero.forEach { (value, source, target) ->
            val error = assertThrows(ConversionException::class.java) {
                ConversionEngine.convert(BigDecimal(value), unit(source), unit(target))
            }
            assertEquals(ConversionException.Code.INVALID_TEMPERATURE, error.code)
        }
        val identityError = assertThrows(ConversionException::class.java) {
            ConversionEngine.convert(BigDecimal("-273.16"), unit("celsius"), unit("celsius"))
        }
        assertEquals(ConversionException.Code.INVALID_TEMPERATURE, identityError.code)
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