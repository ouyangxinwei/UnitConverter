# UnitConverter — Project Specification

## 1. Purpose

Build a practical Android unit conversion application. The application should be easy to use, fast to extend, and maintainable without introducing unnecessary infrastructure.

The development strategy is to establish one working end-to-end business workflow first, verify the technical approach in real application code, and then expand the supported categories and features incrementally.

## 2. Confirmed project decisions

| Decision | Confirmed choice |
|---|---|
| Repository | `ouyangxinwei/UnitConverter` |
| Repository name | Keep the user-created name: `UnitConverter` |
| Platform | Native Android |
| Language | Kotlin |
| UI technology | Android XML Views |
| Minimum SDK | API 24 (Android 7.0) |
| Architecture | Lightweight MVVM and layered responsibilities |
| UI components | Activity / Fragment, XML layouts, ViewModel |
| Persistence for V1.0 | None required |
| Network for V1.0 | None required |
| Build system | Gradle |
| Main development branch | `main` |
| Delivery model | Complete engineering with staged delivery and acceptance |
| Priority | Development speed, practical progress, avoid unnecessary design expansion |
| Test execution | May be temporarily skipped during the initial fast implementation; do not represent unexecuted tests as passed |

## 3. Product scope

### V1.0 — Core conversion

Required categories:

- Length
- Weight / mass
- Area
- Temperature

Core user capabilities:

- Select a conversion category.
- Select source and target units.
- Enter a numeric value.
- Display the converted result as the user types.
- Swap source and target units.
- Clear the input.
- Copy the conversion result.
- Handle empty and invalid input without crashing.
- Display understandable unit names and symbols.

### V1.1 — More conversion categories

Planned categories:

- Volume
- Speed
- Time
- Digital storage

### V1.2 — Personal convenience

Planned capabilities:

- Conversion history.
- Favorite units or frequently used conversions.

### V2.0 — Online and advanced features

Potential capabilities:

- Currency conversion using an exchange-rate data source.
- Exchange-rate refresh and timestamp display.
- Further categories or user-configurable behavior.

Currency conversion is explicitly outside V1.0. It requires external data, freshness handling, and network error handling; it must not delay the core offline conversion experience.

## 4. First end-to-end business workflow

The first implementation target is deliberately narrow:

**Length: 1 meter = 100 centimeters**

1. Open the application.
2. Choose Length.
3. Choose meter (m) as source.
4. Choose centimeter (cm) as target.
5. Enter `1`.
6. Show `100 cm` immediately.
7. Copy the result.

This workflow must cross the real application layers. It is not a mock screen or a hardcoded result.

The workflow establishes the foundation for:
- UI input and state updates.
- Input validation.
- Unit lookup.
- Conversion execution.
- Result formatting.
- Clipboard integration.

After the first workflow is implemented, expand to the other length units, then weight, area, and temperature.

## 5. Engineering principles

1. **Working workflow first.** Prefer a small complete implementation over a large collection of disconnected screens.
2. **Separate UI and business logic.** Activity, Fragment, and XML must not contain conversion formulas.
3. **Centralize unit definitions.** Unit metadata and conversion parameters belong in one controlled location.
4. **Use a common conversion path where appropriate.** Linear units should convert through a canonical base unit.
5. **Treat temperature separately.** Celsius, Fahrenheit, and Kelvin conversions require offsets; a simple multiplier is insufficient.
6. **Separate calculation from display.** Numeric precision and displayed decimal places are different concerns.
7. **Keep the initial architecture lightweight.** One Gradle application module is sufficient for V1.0.
8. **Avoid premature infrastructure.** No database, backend, or network dependency is needed for the initial offline converter.
9. **Keep documentation synchronized.** Update the specification, unit catalog, architecture, and status when implementation decisions change.
10. **Be transparent about verification.** If tests are skipped, record them as deferred rather than passed.

## 6. V1.0 non-goals

The following are not required for the first release:

- Currency exchange rates.
- User accounts or cloud synchronization.
- Backend services.
- Database-backed history.
- Complex plugin or modular architecture.
- Advanced analytics.
- A large settings subsystem.

## 7. Release acceptance

V1.0 is considered ready for release when:

- All four initial categories are available.
- Common conversions produce correct results.
- Temperature conversion handles offset formulas correctly.
- Real-time conversion, swap, clear, and copy work.
- Empty and invalid inputs do not crash the app.
- The app builds as a Release APK and installs on a supported Android device.
- Documentation describes the delivered behavior and any known limitations.

If test execution is deferred, the release record must explicitly state that fact and list the remaining verification work.
