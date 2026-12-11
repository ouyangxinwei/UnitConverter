# Architecture

## 1. Overview

V1.0 uses a lightweight layered architecture with MVVM state management. The project remains a single Android application module; no database, network layer, or multi-module setup is required.

```text
XML Views / MainActivity
        |
        | user actions and rendering
        v
UnitConverterViewModel
        |
        +---- UnitCatalog
        |
        +---- ConversionInputParser
        |
        +---- ConversionEngine
        |
        v
UnitConverterUiState
        |
        v
MainActivity renders localized text and handles Android clipboard
```

## 2. Presentation

Implementation:
- `MainActivity.kt`: binds XML views, forwards user actions, renders state, handles clipboard, and applies system-bar insets.
- `presentation/viewmodel/UnitConverterViewModel.kt`: owns selected category, source/target unit IDs, input, calculation result, and validation state.

The Activity must not implement conversion formulas or parse numeric input. It may resolve Android string resources and format a result for display.

The ViewModel uses AndroidX Lifecycle ViewModel so state survives Activity recreation. Its state is a small immutable data class replaced after each user action; no additional state-management framework is needed.

## 3. Domain

Packages:
- `domain/model/`: categories, unit definitions, and conversion strategies.
- `domain/converter/`: conversion engine, result, exceptions, and formatter.
- `domain/validator/`: locale-aware decimal input parser.

The conversion engine remains independent of Android UI classes. Linear units convert through their category's canonical base unit. Temperature converts through Kelvin.

## 4. Data

`data/units/UnitCatalog.kt` is the single source of truth for the 23 V1.0 units. Stable unit IDs and resource keys are separate from localized labels.

No database or remote repository is required for V1.0.

## 5. Input and numeric rules

- Parse using the active app locale's decimal separator.
- Reject grouping separators in input to avoid ambiguous values such as `1,234`.
- Limit raw input to 64 characters.
- Limit scientific-notation exponent magnitude to 1000.
- Use BigDecimal / DECIMAL128 for conversion calculations.
- Keep calculation precision separate from display rounding.
- Display formatting uses locale-specific symbols and removes unnecessary trailing zeros.
- Reject temperatures below absolute zero.

## 6. Android window behavior

The app targets SDK 35. `MainActivity` opts into edge-to-edge layout and applies system-bar, display-cutout, and IME insets to the root ScrollView using AndroidX Core compatibility APIs. The Activity uses resize behavior so the input remains usable when the keyboard is visible. Device verification is still required for Android 14/15, gesture and three-button navigation, and cutout devices.

## 7. Source structure

```text
app/src/main/java/com/ouyangxinwei/unitconverter/
├── MainActivity.kt
├── presentation/
│   └── viewmodel/
│       └── UnitConverterViewModel.kt
├── domain/
│   ├── model/
│   ├── converter/
│   └── validator/
└── data/
    └── units/
```

Tests are kept in `app/src/test/` for local JVM execution. Android integration and UI tests can be added only when a concrete acceptance need exists.

## 8. Architecture constraints

- Keep one Android app module for V1.0.
- Do not add a database, Go backend, network dependency, or complex Clean Architecture layers.
- Keep unit definitions centralized.
- Keep conversion logic outside the Activity.
- Add abstractions only when they solve a current maintenance or testability problem.
