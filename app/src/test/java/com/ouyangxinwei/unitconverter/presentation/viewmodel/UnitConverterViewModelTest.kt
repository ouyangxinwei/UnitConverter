package com.ouyangxinwei.unitconverter.presentation.viewmodel

import com.ouyangxinwei.unitconverter.domain.model.UnitCategory
import java.math.BigDecimal
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitConverterViewModelTest {
    @Test
    fun startsWithLengthMeterToCentimeter() {
        val viewModel = UnitConverterViewModel()
        assertEquals(UnitCategory.LENGTH, viewModel.state.category)
        assertEquals("meter", viewModel.state.sourceUnitId)
        assertEquals("centimeter", viewModel.state.targetUnitId)
        assertNull(viewModel.state.result)
        assertEquals(ConversionUiError.EMPTY_INPUT, viewModel.state.error)
    }

    @Test
    fun convertsInputAndUpdatesAfterSwappingUnits() {
        val viewModel = UnitConverterViewModel()
        viewModel.setInput("1", Locale.US)
        assertDecimal("100", viewModel.state.result)
        viewModel.swapUnits()
        assertEquals("centimeter", viewModel.state.sourceUnitId)
        assertEquals("meter", viewModel.state.targetUnitId)
        assertDecimal("0.01", viewModel.state.result)
    }

    @Test
    fun changingCategoryKeepsInputAndUsesCategoryDefaults() {
        val viewModel = UnitConverterViewModel()
        viewModel.setInput("2.5", Locale.US)
        viewModel.selectCategory(UnitCategory.WEIGHT)
        assertEquals("2.5", viewModel.state.input)
        assertEquals("kilogram", viewModel.state.sourceUnitId)
        assertEquals("gram", viewModel.state.targetUnitId)
        assertDecimal("2500", viewModel.state.result)
    }

    @Test
    fun intermediateInputClearsResultWithoutShowingInvalidError() {
        val viewModel = UnitConverterViewModel()
        viewModel.setInput("1", Locale.US)
        assertTrue(viewModel.state.canCopy)
        viewModel.setInput("-", Locale.US)
        assertEquals("-", viewModel.state.input)
        assertNull(viewModel.state.result)
        assertTrue(!viewModel.state.canCopy)
        assertEquals(ConversionUiError.INCOMPLETE_INPUT, viewModel.state.error)
        viewModel.setInput("-2", Locale.US)
        assertDecimal("-200", viewModel.state.result)
        assertEquals(ConversionUiError.NONE, viewModel.state.error)
    }

    @Test
    fun invalidInputRemainsAnErrorAndDisablesCopy() {
        val viewModel = UnitConverterViewModel()
        viewModel.setInput("not-a-number", Locale.US)
        assertNull(viewModel.state.result)
        assertTrue(!viewModel.state.canCopy)
        assertEquals(ConversionUiError.INVALID_INPUT, viewModel.state.error)
    }

    @Test
    fun temperatureNegativeValuesAndAbsoluteZeroAreHandled() {
        val viewModel = UnitConverterViewModel()
        viewModel.selectCategory(UnitCategory.TEMPERATURE)
        viewModel.setInput("-40", Locale.US)
        assertDecimal("-40", viewModel.state.result)
        viewModel.setInput("-273.15", Locale.US)
        assertDecimal("-459.67", viewModel.state.result)
        viewModel.setInput("-273.16", Locale.US)
        assertNull(viewModel.state.result)
        assertEquals(ConversionUiError.INVALID_TEMPERATURE, viewModel.state.error)
        assertTrue(!viewModel.state.canCopy)
    }

    @Test
    fun swappingUnitsKeepsInvalidTemperatureStateUntilInputChanges() {
        val viewModel = UnitConverterViewModel()
        viewModel.selectCategory(UnitCategory.TEMPERATURE)
        viewModel.setInput("-273.16", Locale.US)
        viewModel.swapUnits()
        assertEquals("fahrenheit", viewModel.state.sourceUnitId)
        assertEquals("celsius", viewModel.state.targetUnitId)
        assertNull(viewModel.state.result)
        assertEquals(ConversionUiError.INVALID_TEMPERATURE, viewModel.state.error)
        viewModel.setInput("-459.67", Locale.US)
        assertDecimal("-273.15", viewModel.state.result)
    }

    @Test
    fun repeatedCategoryChangesKeepInputAndResetOnlyUnitSelection() {
        val viewModel = UnitConverterViewModel()
        viewModel.setInput("2", Locale.US)
        viewModel.selectCategory(UnitCategory.TEMPERATURE)
        assertEquals("2", viewModel.state.input)
        assertEquals("celsius", viewModel.state.sourceUnitId)
        assertEquals("fahrenheit", viewModel.state.targetUnitId)
        assertDecimal("35.6", viewModel.state.result)

        viewModel.selectCategory(UnitCategory.AREA)
        assertEquals("2", viewModel.state.input)
        assertEquals("square_meter", viewModel.state.sourceUnitId)
        assertEquals("square_meter", viewModel.state.targetUnitId)
        assertDecimal("2", viewModel.state.result)

        viewModel.selectCategory(UnitCategory.WEIGHT)
        assertEquals("2", viewModel.state.input)
        assertEquals("kilogram", viewModel.state.sourceUnitId)
        assertEquals("gram", viewModel.state.targetUnitId)
        assertDecimal("2000", viewModel.state.result)

        viewModel.selectCategory(UnitCategory.LENGTH)
        assertEquals("meter", viewModel.state.sourceUnitId)
        assertEquals("centimeter", viewModel.state.targetUnitId)
        assertDecimal("200", viewModel.state.result)
    }

    @Test
    fun localeDecimalInputIsConverted() {
        val viewModel = UnitConverterViewModel()
        viewModel.setInput("1,5", Locale.GERMANY)
        assertDecimal("150", viewModel.state.result)
    }

    private fun assertDecimal(expected: String, actual: BigDecimal?) {
        assertEquals(0, BigDecimal(expected).compareTo(requireNotNull(actual)))
    }
}