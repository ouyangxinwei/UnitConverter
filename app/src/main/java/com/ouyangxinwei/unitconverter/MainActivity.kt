package com.ouyangxinwei.unitconverter

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import com.ouyangxinwei.unitconverter.domain.converter.ConversionFormatter
import com.ouyangxinwei.unitconverter.domain.model.UnitCategory
import com.ouyangxinwei.unitconverter.domain.model.UnitDefinition
import com.ouyangxinwei.unitconverter.presentation.viewmodel.ConversionUiError
import com.ouyangxinwei.unitconverter.presentation.viewmodel.UnitConverterViewModel
import kotlin.math.max

class MainActivity : Activity() {
    private lateinit var categorySpinner: Spinner
    private lateinit var sourceSpinner: Spinner
    private lateinit var targetSpinner: Spinner
    private lateinit var inputField: EditText
    private lateinit var resultValue: TextView
    private lateinit var resultUnit: TextView
    private lateinit var statusMessage: TextView
    private lateinit var copyButton: Button
    private lateinit var clearButton: Button
    private lateinit var viewModel: UnitConverterViewModel

    private val categories = UnitCategory.entries.toList()
    private lateinit var formatter: ConversionFormatter
    private var updatingSpinners = false
    private var categorySelectionInitialized = false
    private var displayedCategory: UnitCategory? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContentView(R.layout.activity_main)
        formatter = ConversionFormatter(locale = resources.configuration.locales[0])
        applyWindowInsets()
        viewModel = ViewModelProvider(this)[UnitConverterViewModel::class.java]
        viewModel.setInput(viewModel.state.input, resources.configuration.locales[0])
        bindViews()
        setupCategorySpinner()
        renderState()
        setupListeners()
    }

    private fun applyWindowInsets() {
        val root = findViewById<View>(R.id.rootContainer)
        val initialPadding = Insets.of(
            root.paddingLeft, root.paddingTop, root.paddingRight, root.paddingBottom
        )
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, windowInsets ->
            val bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(
                initialPadding.left + bars.left,
                initialPadding.top + bars.top,
                initialPadding.right + bars.right,
                initialPadding.bottom + max(bars.bottom, ime.bottom)
            )
            windowInsets
        }
        ViewCompat.requestApplyInsets(root)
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
        clearButton = findViewById(R.id.clearButton)
    }

    private fun createSpinnerAdapter(labels: List<String>): ArrayAdapter<String> =
        ArrayAdapter(this, R.layout.spinner_item, labels).also {
            it.setDropDownViewResource(R.layout.spinner_dropdown_item)
        }

    private fun setupCategorySpinner() {
        categorySpinner.adapter = createSpinnerAdapter(categories.map(::categoryLabel))
    }

    private fun setupListeners() {
        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!categorySelectionInitialized) {
                    categorySelectionInitialized = true
                    return
                }
                if (!updatingSpinners) {
                    viewModel.selectCategory(categories[position])
                    renderState()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        val unitListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (updatingSpinners) return
                val unit = viewModel.units.getOrNull(position) ?: return
                if (parent === sourceSpinner) viewModel.selectSource(unit.id)
                else viewModel.selectTarget(unit.id)
                renderState()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        sourceSpinner.onItemSelectedListener = unitListener
        targetSpinner.onItemSelectedListener = unitListener

        inputField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setInput(s?.toString().orEmpty(), resources.configuration.locales[0])
                renderState()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        findViewById<Button>(R.id.swapButton).setOnClickListener {
            viewModel.swapUnits()
            renderState()
        }
        clearButton.setOnClickListener {
            inputField.text?.clear()
            inputField.requestFocus()
        }
        inputField.setOnEditorActionListener { view, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(view.windowToken, 0)
                view.clearFocus()
                true
            } else {
                false
            }
        }

        copyButton.setOnClickListener { copyResultToClipboard() }
    }

    private fun renderState() {
        val state = viewModel.state
        if (inputField.text.toString() != state.input) {
            inputField.setText(state.input)
            inputField.setSelection(inputField.text.length)
        }
        updatingSpinners = true

        if (displayedCategory != state.category) {
            displayedCategory = state.category
            val labels = viewModel.units.map { "${unitLabel(it)}  (${it.symbol})" }
            val adapter = createSpinnerAdapter(labels)
            sourceSpinner.adapter = adapter
            targetSpinner.adapter = adapter
            categorySpinner.setSelection(categories.indexOf(state.category))
        }

        val sourcePosition = viewModel.units.indexOfFirst { it.id == state.sourceUnitId }
        val targetPosition = viewModel.units.indexOfFirst { it.id == state.targetUnitId }
        if (sourcePosition >= 0 && sourceSpinner.selectedItemPosition != sourcePosition) {
            sourceSpinner.setSelection(sourcePosition)
        }
        if (targetPosition >= 0 && targetSpinner.selectedItemPosition != targetPosition) {
            targetSpinner.setSelection(targetPosition)
        }
        updatingSpinners = false

        val target = viewModel.selectedTarget()
        resultUnit.text = target?.symbol.orEmpty()
        resultValue.contentDescription = state.result?.let {
            "${formatter.format(it)} ${target?.symbol.orEmpty()}"
        } ?: getString(R.string.result_unavailable)
        resultValue.text = state.result?.let(formatter::format) ?: getString(R.string.result_unavailable)
        copyButton.isEnabled = state.canCopy
        clearButton.isEnabled = state.input.isNotEmpty()

        statusMessage.text = when (state.error) {
            ConversionUiError.EMPTY_INPUT -> getString(R.string.enter_value_hint)
            ConversionUiError.INCOMPLETE_INPUT -> getString(R.string.input_incomplete_hint)
            ConversionUiError.NONE -> getString(R.string.conversion_success)
            ConversionUiError.INVALID_INPUT -> getString(R.string.error_invalid_input)
            ConversionUiError.INVALID_TEMPERATURE -> getString(R.string.error_invalid_temperature)
            ConversionUiError.CATEGORY_MISMATCH -> getString(R.string.error_category_mismatch)
            ConversionUiError.INVALID_DEFINITION -> getString(R.string.error_conversion_definition)
            ConversionUiError.CALCULATION -> getString(R.string.error_calculation)
        }
        val statusColor = when (state.error) {
            ConversionUiError.EMPTY_INPUT, ConversionUiError.INCOMPLETE_INPUT -> R.color.text_secondary
            ConversionUiError.NONE -> R.color.accent
            else -> R.color.text_error
        }
        statusMessage.setTextColor(getColor(statusColor))
    }

    private fun copyResultToClipboard() {
        val result = viewModel.state.result ?: return
        val target = viewModel.selectedTarget() ?: return
        val textToCopy = "${formatter.format(result)} ${target.symbol}"
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.clipboard_label), textToCopy))
        Toast.makeText(this, getString(R.string.copy_success), Toast.LENGTH_SHORT).show()
    }

    private fun categoryLabel(category: UnitCategory): String = when (category) {
        UnitCategory.LENGTH -> getString(R.string.category_length)
        UnitCategory.WEIGHT -> getString(R.string.category_weight)
        UnitCategory.AREA -> getString(R.string.category_area)
        UnitCategory.TEMPERATURE -> getString(R.string.category_temperature)
    }

    private fun unitLabel(unit: UnitDefinition): String {
        val resourceId = resources.getIdentifier("unit_${unit.id}", "string", packageName)
        return if (resourceId != 0) getString(resourceId) else unit.id
    }
}