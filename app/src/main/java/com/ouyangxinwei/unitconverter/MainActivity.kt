package com.ouyangxinwei.unitconverter

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.ouyangxinwei.unitconverter.data.units.UnitCatalog
import com.ouyangxinwei.unitconverter.domain.converter.ConversionEngine
import com.ouyangxinwei.unitconverter.domain.converter.ConversionException
import com.ouyangxinwei.unitconverter.domain.converter.ConversionFormatter
import com.ouyangxinwei.unitconverter.domain.model.UnitCategory
import com.ouyangxinwei.unitconverter.domain.model.UnitDefinition
import com.ouyangxinwei.unitconverter.domain.validator.ConversionInputParser

class MainActivity : Activity() {
    private lateinit var categorySpinner: Spinner
    private lateinit var sourceSpinner: Spinner
    private lateinit var targetSpinner: Spinner
    private lateinit var inputField: EditText
    private lateinit var resultValue: TextView
    private lateinit var resultUnit: TextView
    private lateinit var statusMessage: TextView
    private lateinit var copyButton: Button
    private var selectedUnits: List<UnitDefinition> = emptyList()
    private var updatingSpinners = false
    private var hasValidResult = false
    private val categories = UnitCategory.entries.toList()
    private val formatter = ConversionFormatter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindViews()
        setupCategorySpinner()
        setupListeners()
        updateUnits(UnitCategory.LENGTH)
        updateConversion()
    }

    private fun bindViews() {
        categorySpinner = findViewById(R.id.categorySpinner)
        sourceSpinner = findViewById(R.id.sourceUnitSpinner)
        targetSpinner = findViewById(R.id.targetUnitSpinner)
        inputField = findViewById(R.id.inputValue)
        resultValue = findViewById(R.id.resultValue)
        resultUnit = findViewById(R.id.resultUnit)
        statusMessage = findViewById(R.id.statusMessage)
        copyButton = findViewById(R.id.copyButton)
        copyButton.isEnabled = false
    }

    private fun setupCategorySpinner() {
        categorySpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, categories.map(::categoryLabel)
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
    }

    private fun setupListeners() {
        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!updatingSpinners) updateUnits(categories[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        val unitListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateConversion()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        sourceSpinner.onItemSelectedListener = unitListener
        targetSpinner.onItemSelectedListener = unitListener
        inputField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateConversion()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        findViewById<Button>(R.id.swapButton).setOnClickListener {
            val from = sourceSpinner.selectedItemPosition
            val to = targetSpinner.selectedItemPosition
            if (from >= 0 && to >= 0) {
                sourceSpinner.setSelection(to)
                targetSpinner.setSelection(from)
            }
        }
        findViewById<Button>(R.id.clearButton).setOnClickListener {
            inputField.text?.clear()
            inputField.requestFocus()
        }
        copyButton.setOnClickListener { copyResultToClipboard() }
    }

    private fun copyResultToClipboard() {
        if (!hasValidResult) return
        val target = selectedUnits.getOrNull(targetSpinner.selectedItemPosition) ?: return
        val textToCopy = "${resultValue.text} ${target.symbol}"
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.clipboard_label), textToCopy))
        Toast.makeText(this, getString(R.string.copy_success), Toast.LENGTH_SHORT).show()
    }

    private fun updateUnits(category: UnitCategory) {
        selectedUnits = UnitCatalog.forCategory(category)
        val labels = selectedUnits.map { "${unitLabel(it)}  (${it.symbol})" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        updatingSpinners = true
        sourceSpinner.adapter = adapter
        targetSpinner.adapter = adapter
        val baseIndex = selectedUnits.indexOfFirst { it.id == category.baseUnitId }.coerceAtLeast(0)
        sourceSpinner.setSelection(baseIndex)
        targetSpinner.setSelection(
            selectedUnits.indexOfFirst { it.id == defaultTargetId(category) }.takeIf { it >= 0 }
                ?: baseIndex
        )
        updatingSpinners = false
        updateConversion()
    }

    private fun updateConversion() {
        if (!::sourceSpinner.isInitialized || selectedUnits.isEmpty()) return
        val source = selectedUnits.getOrNull(sourceSpinner.selectedItemPosition) ?: return
        val target = selectedUnits.getOrNull(targetSpinner.selectedItemPosition) ?: return
        val rawInput = inputField.text?.toString().orEmpty()
        resultUnit.text = target.symbol
        if (rawInput.isBlank()) {
            showUnavailableResult(getString(R.string.enter_value_hint))
            return
        }
        try {
            val value = ConversionInputParser.parse(rawInput)
            val result = ConversionEngine.convert(value, source, target)
            resultValue.text = formatter.format(result.value)
            statusMessage.text = getString(R.string.conversion_success)
            hasValidResult = true
            copyButton.isEnabled = true
        } catch (exception: ConversionException) {
            val message = when (exception.code) {
                ConversionException.Code.INVALID_INPUT -> getString(R.string.error_invalid_input)
                ConversionException.Code.INVALID_TEMPERATURE -> getString(R.string.error_invalid_temperature)
                ConversionException.Code.UNIT_CATEGORY_MISMATCH -> getString(R.string.error_category_mismatch)
                ConversionException.Code.INVALID_CONVERSION_DEFINITION -> getString(R.string.error_conversion_definition)
            }
            showUnavailableResult(message)
        } catch (exception: ArithmeticException) {
            showUnavailableResult(getString(R.string.error_calculation))
        }
    }

    private fun showUnavailableResult(message: String) {
        resultValue.text = getString(R.string.result_unavailable)
        statusMessage.text = message
        hasValidResult = false
        copyButton.isEnabled = false
    }

    private fun categoryLabel(category: UnitCategory): String = when (category) {
        UnitCategory.LENGTH -> getString(R.string.category_length)
        UnitCategory.WEIGHT -> getString(R.string.category_weight)
        UnitCategory.AREA -> getString(R.string.category_area)
        UnitCategory.TEMPERATURE -> getString(R.string.category_temperature)
    }

    private fun unitLabel(unit: UnitDefinition): String = when (unit.id) {
        "millimeter" -> getString(R.string.unit_millimeter)
        "centimeter" -> getString(R.string.unit_centimeter)
        "meter" -> getString(R.string.unit_meter)
        "kilometer" -> getString(R.string.unit_kilometer)
        "inch" -> getString(R.string.unit_inch)
        "foot" -> getString(R.string.unit_foot)
        "yard" -> getString(R.string.unit_yard)
        "mile" -> getString(R.string.unit_mile)
        "milligram" -> getString(R.string.unit_milligram)
        "gram" -> getString(R.string.unit_gram)
        "kilogram" -> getString(R.string.unit_kilogram)
        "tonne" -> getString(R.string.unit_tonne)
        "ounce" -> getString(R.string.unit_ounce)
        "pound" -> getString(R.string.unit_pound)
        "square_centimeter" -> getString(R.string.unit_square_centimeter)
        "square_meter" -> getString(R.string.unit_square_meter)
        "hectare" -> getString(R.string.unit_hectare)
        "square_kilometer" -> getString(R.string.unit_square_kilometer)
        "square_foot" -> getString(R.string.unit_square_foot)
        "acre" -> getString(R.string.unit_acre)
        "celsius" -> getString(R.string.unit_celsius)
        "fahrenheit" -> getString(R.string.unit_fahrenheit)
        "kelvin" -> getString(R.string.unit_kelvin)
        else -> unit.id
    }

    private fun defaultTargetId(category: UnitCategory): String = when (category) {
        UnitCategory.LENGTH -> "centimeter"
        UnitCategory.WEIGHT -> "gram"
        UnitCategory.AREA -> "square_meter"
        UnitCategory.TEMPERATURE -> "fahrenheit"
    }
}
