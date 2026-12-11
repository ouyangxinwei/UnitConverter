package com.ouyangxinwei.unitconverter.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.ouyangxinwei.unitconverter.data.units.UnitCatalog
import com.ouyangxinwei.unitconverter.domain.converter.ConversionEngine
import com.ouyangxinwei.unitconverter.domain.converter.ConversionException
import com.ouyangxinwei.unitconverter.domain.model.UnitCategory
import com.ouyangxinwei.unitconverter.domain.model.UnitDefinition
import com.ouyangxinwei.unitconverter.domain.validator.ConversionInputParser
import java.math.BigDecimal
import java.util.Locale

enum class ConversionUiError {
    EMPTY_INPUT,
    INCOMPLETE_INPUT,
    NONE,
    INVALID_INPUT,
    INVALID_TEMPERATURE,
    CATEGORY_MISMATCH,
    INVALID_DEFINITION,
    CALCULATION
}

data class UnitConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val sourceUnitId: String = UnitCategory.LENGTH.baseUnitId,
    val targetUnitId: String = "centimeter",
    val input: String = "",
    val result: BigDecimal? = null,
    val error: ConversionUiError = ConversionUiError.EMPTY_INPUT
) {
    val canCopy: Boolean get() = result != null
}

class UnitConverterViewModel : ViewModel() {
    var state: UnitConverterUiState = UnitConverterUiState()
        private set

    private var inputLocale: Locale = Locale.getDefault()

    val units: List<UnitDefinition>
        get() = UnitCatalog.forCategory(state.category)

    fun selectCategory(category: UnitCategory) {
        val categoryUnits = UnitCatalog.forCategory(category)
        // Celsius is the familiar entry scale for people; Kelvin remains the
        // canonical calculation base inside the conversion engine.
        val sourceId = if (category == UnitCategory.TEMPERATURE) "celsius" else category.baseUnitId
        val defaultTarget = when (category) {
            UnitCategory.LENGTH -> "centimeter"
            UnitCategory.WEIGHT -> "gram"
            UnitCategory.AREA -> "square_meter"
            UnitCategory.TEMPERATURE -> "fahrenheit"
        }
        state = state.copy(
            category = category,
            sourceUnitId = sourceId,
            targetUnitId = categoryUnits.firstOrNull { it.id == defaultTarget }?.id ?: sourceId
        )
        recalculate()
    }

    fun setInput(input: String, locale: Locale = Locale.getDefault()) {
        inputLocale = locale
        state = state.copy(input = input)
        recalculate()
    }

    fun selectSource(unitId: String) {
        if (units.any { it.id == unitId }) {
            state = state.copy(sourceUnitId = unitId)
            recalculate()
        }
    }

    fun selectTarget(unitId: String) {
        if (units.any { it.id == unitId }) {
            state = state.copy(targetUnitId = unitId)
            recalculate()
        }
    }

    fun swapUnits() {
        state = state.copy(
            sourceUnitId = state.targetUnitId,
            targetUnitId = state.sourceUnitId
        )
        recalculate()
    }

    fun clearInput() {
        state = state.copy(input = "")
        recalculate()
    }

    fun selectedTarget(): UnitDefinition? = units.firstOrNull { it.id == state.targetUnitId }

    private fun recalculate() {
        if (state.input.isBlank()) {
            state = state.copy(result = null, error = ConversionUiError.EMPTY_INPUT)
            return
        }

        try {
            val source = units.firstOrNull { it.id == state.sourceUnitId }
                ?: throw IllegalStateException("Source unit is unavailable.")
            val target = units.firstOrNull { it.id == state.targetUnitId }
                ?: throw IllegalStateException("Target unit is unavailable.")
            val value = ConversionInputParser.parse(state.input, inputLocale)
            val result = ConversionEngine.convert(value, source, target)
            state = state.copy(result = result.value, error = ConversionUiError.NONE)
        } catch (exception: ConversionException) {
            val error = when (exception.code) {
                ConversionException.Code.INCOMPLETE_INPUT -> ConversionUiError.INCOMPLETE_INPUT
                ConversionException.Code.INVALID_INPUT -> ConversionUiError.INVALID_INPUT
                ConversionException.Code.INVALID_TEMPERATURE -> ConversionUiError.INVALID_TEMPERATURE
                ConversionException.Code.UNIT_CATEGORY_MISMATCH -> ConversionUiError.CATEGORY_MISMATCH
                ConversionException.Code.INVALID_CONVERSION_DEFINITION -> ConversionUiError.INVALID_DEFINITION
            }
            state = state.copy(result = null, error = error)
        } catch (exception: ArithmeticException) {
            state = state.copy(result = null, error = ConversionUiError.CALCULATION)
        } catch (exception: IllegalStateException) {
            state = state.copy(result = null, error = ConversionUiError.CALCULATION)
        }
    }
}