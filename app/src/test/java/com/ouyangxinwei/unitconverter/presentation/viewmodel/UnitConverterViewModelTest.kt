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
    fun invalidInputDisablesCopyAndClearsResult() {
        val viewModel = UnitConverterViewModel()
        viewModel.setInput("not-a-number", Locale.US)

        assertNull(viewModel.state.result)
        assertTrue(!viewModel.state.canCopy)
        assertEquals(ConversionUiError.INVALID_INPUT, viewModel.state.error)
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
