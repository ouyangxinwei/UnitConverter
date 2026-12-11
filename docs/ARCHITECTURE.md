# Architecture

## 1. Overview

Use a lightweight layered architecture with MVVM presentation state management.

The initial implementation should remain a single Android application module. The purpose of the layers is to keep business rules independent of UI code, not to create unnecessary abstractions.

```text
Android UI (XML + Activity/Fragment)
              |
              v
          ViewModel
              |
              v
       Domain / Converter
              |
       Unit definitions
              |
              v
       Conversion result
              |
              v
        UI presentation
```

## 2. Responsibilities

### Presentation

Suggested packages:

- `presentation/activity/`
- `presentation/fragment/` (only if needed)
- `presentation/viewmodel/`
- `presentation/adapter/`

Responsibilities:

- Render the current state.
- Receive user input and selection changes.
- Forward user intent to ViewModel.
- Display formatted results and validation messages.
- Handle Android-specific clipboard interaction.

Presentation code must not implement conversion formulas.

### Domain

Suggested packages:

- `domain/model/`
- `domain/converter/`
- `domain/validator/`

Responsibilities:

- Define conversion categories and unit models.
- Validate conversion inputs.
- Execute conversion calculations.
- Return calculation results independently of Android widgets.

The conversion engine should be plain Kotlin where practical, so it can be exercised without launching an Activity.

### Data

Suggested package:

- `data/units/`

Responsibilities:

- Provide the centralized unit catalog.
- Keep unit identifiers, symbols, display names, and conversion parameters together.
- Supply category-specific unit lists.

No database or remote repository is required for V1.0. Static in-app definitions are sufficient.

## 3. Core models

A suggested conceptual model:

```kotlin
enum class UnitCategory {
    LENGTH,
    WEIGHT,
    AREA,
    TEMPERATURE
}

data class UnitDefinition(
    val id: String,
    val category: UnitCategory,
    val symbol: String,
    val displayNameKey: String,
    val baseFactor: Double? = null
)
```

This is a starting point, not a requirement to use these exact property names. Temperature units need a conversion strategy that supports offsets rather than relying on `baseFactor` alone.

Keep stable unit IDs separate from localized display names. Do not use translated labels as identifiers.

## 4. Conversion strategy

### Linear units

Convert source value to a canonical base unit, then from the base unit to the target:

```text
baseValue = input × sourceFactor
result    = baseValue ÷ targetFactor
```

Each category defines its own canonical base unit. Example choices:

- Length: meter (m)
- Weight: kilogram (kg)
- Area: square meter (m²)

### Temperature

Use explicit conversion formulas or a canonical Kelvin representation:

```text
Celsius to Fahrenheit: F = C × 9 / 5 + 32
Fahrenheit to Celsius: C = (F - 32) × 5 / 9
Celsius to Kelvin:     K = C + 273.15
Kelvin to Celsius:     C = K - 273.15
```

The implementation must also define how to handle values below absolute zero.

## 5. Precision and formatting

- Do not assume that formatting to four decimal places solves calculation precision.
- Keep calculation values separate from display strings.
- Define one consistent rounding policy.
- Avoid displaying unnecessary trailing zeros.
- Consider decimal arithmetic for conversions where binary floating-point representation creates visible issues.
- Validate overflow, non-finite values, and unsupported input.

The exact numeric representation can be chosen during implementation, but it must be consistent across categories.

## 6. Input and UI state

The ViewModel should expose the state needed by the screen, such as:

- Selected category.
- Source unit.
- Target unit.
- Input text.
- Converted result.
- Validation or error message.
- Whether the result can be copied.

The UI should react to state changes rather than directly owning business calculations.

## 7. Suggested source structure

```text
app/src/main/java/<package>/
├── presentation/
│   ├── activity/
│   ├── fragment/
│   ├── viewmodel/
│   └── adapter/
├── domain/
│   ├── model/
│   ├── converter/
│   └── validator/
└── data/
    └── units/
```

Resources:

```text
app/src/main/res/
├── layout/
├── values/
├── values-ja/
├── values-zh/
└── drawable/
```

Tests, when enabled:

- `app/src/test/` for local business logic tests.
- `app/src/androidTest/` for Android integration/UI tests.

## 8. Architecture evolution

Do not split into multiple Gradle modules in V1.0. Revisit module separation only when there is a concrete need, such as independently maintained features, substantial build-time concerns, or reuse by another application.
