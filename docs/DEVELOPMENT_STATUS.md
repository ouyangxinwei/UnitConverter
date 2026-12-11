# Development Status

Last updated: 2026-12-11

## Project baseline

- Repository: `ouyangxinwei/UnitConverter`
- Main branch: `main`
- Platform: Android
- Language / UI: Kotlin + XML Views
- Minimum SDK: API 24
- Compile / target SDK: 35 / 35
- Android Gradle Plugin: 8.7.3
- Kotlin plugin: 2.0.21
- Gradle wrapper: 8.9
- JVM target: 17
- Application ID: `com.ouyangxinwei.unitconverter`
- V1.0 scope: length, weight/mass, area, temperature
- Delivery approach: direct commits to `main`
- Test execution: deferred until a suitable JDK 17 / Android SDK environment is available

## Phase tracking

| Phase | Scope | Implementation | Verification |
|---|---|---|---|
| Phase 0 | Project initialization | Done | Pending |
| Phase 1 | Unit domain model and 23-unit catalog | Done | Pending |
| Phase 2 | Conversion engine and parser | Done | Pending |
| Phase 3 | Basic XML conversion UI | Done | Pending |
| Phase 4 | Swap, clear, copy, error states | Done | Pending |
| Phase 5 | Localization and automated test implementation | Done | Tests not run |
| Phase 6 | Release configuration and guide | Done | APK not built or signed |
| Phase 6.1 | V1.0 quality fixes | Implemented on main | Build, tests, and device verification pending |
| Phase 7.0 | V1.0 usability refinement | Three implementation batches complete | Build, tests, and device verification pending |

## Phase 6.1 — V1.0 quality fixes

### Architecture
- [x] Add `UnitConverterViewModel` using AndroidX Lifecycle.
- [x] Move category, source/target selection, input, result, and error state out of MainActivity.
- [x] Keep Android clipboard and localized resource rendering in MainActivity.
- [x] Keep a single app module and avoid unnecessary architecture layers.

### Android 15 edge-to-edge
- [x] Enable edge-to-edge window layout.
- [x] Apply system-bar, display-cutout, and IME insets to the root ScrollView using AndroidX Core; enable resize behavior for the keyboard.
- [ ] Verify Android 14/15, gesture/three-button navigation, and cutout devices.

### Locale-aware input
- [x] Parse the active locale's decimal separator.
- [x] Reject grouping separators in input to avoid ambiguous interpretation.
- [x] Limit input length to 64 characters in parser and input control.
- [x] Limit scientific-notation exponent magnitude to 1000.
- [x] Retain the active input locale when the user changes units or category.

### Regression test implementation
- [x] Add all-unit identity conversion coverage.
- [x] Add same-category pair round-trip coverage.
- [x] Add negative and zero conversion cases.
- [x] Add locale decimal separator cases.
- [x] Add ambiguous grouping, overlong input, and exponent boundary cases.
- [x] Add large-number formatting coverage.
- [ ] Execute JVM tests.
- [ ] Build Debug and Release variants.

### Release polish
- [x] Add a launcher vector icon and reference it in the manifest.
- [x] Keep release signing environment-based and secrets outside Git.
- [ ] Verify launcher icon on API 24 and current Android versions.
- [ ] Generate and verify APKs.

## Phase 7.0 — V1.0 usability refinement

### Batch 1 — state and accessibility
- [x] Restore the current input from ViewModel state when the Activity is recreated.
- [x] Ignore the category Spinner's initial selection callback so restored unit choices are not reset.
- [x] Keep the cursor at the end when restoring the input text.
- [x] Make the keyboard Done action dismiss the keyboard and clear input focus.
- [x] Associate visible field labels with their controls for accessibility services.
- [x] Announce result and status changes through accessibility live regions.
- [x] Add ViewModel regression tests for initial state, conversion, swap, category defaults, invalid input, and locale decimals.
- [ ] Verify rotation / Activity recreation, keyboard behavior, and TalkBack on device.

### Batch 2 — layout, selectors, and input feedback
- [x] Give the result value the full available row width and place its unit symbol below it, reducing clipping on narrow screens.
- [x] Allow long results to wrap naturally without a fixed line limit, using the screen's scroll container when needed.
- [x] Add consistent custom selected-item and dropdown text layouts for category and unit selectors.
- [x] Increase selector touch height to 56dp.
- [x] Enforce the parser's 64-character input limit at the EditText as well.
- [x] Disable Clear while the input is empty.
- [x] Use distinct neutral, success, and error colors for status feedback.
- [x] Clarify invalid-number guidance in English, Simplified Chinese, and Japanese.
- [x] Add a regression test for very large formatted values.
- [ ] Verify long unit names, large font scaling, and narrow-screen layouts on device.

### Batch 3 — conversion boundaries and state consistency
- [x] Distinguish incomplete numeric input (for example `-`, `.`, `1e+`) from malformed input.
- [x] Keep the result empty and Copy disabled while the input is incomplete; show a neutral localized hint instead of an error.
- [x] Keep genuinely malformed input and below-absolute-zero temperatures as errors.
- [x] Verify absolute-zero conversions across Celsius, Fahrenheit, and Kelvin in regression test cases.
- [x] Cover negative temperatures above absolute zero, including -40 °C / -40 °F.
- [x] Cover swapping units while a valid or invalid temperature is present.
- [x] Cover repeated category changes while retaining the entered value and applying each category's default units.
- [ ] Execute the expanded JVM test suite.
- [ ] Verify sign, decimal, and exponent entry on device keyboards.

## Earlier phase summary

- Four categories and 23 unit definitions are centralized in `UnitCatalog`.
- Linear conversions use category base units; temperature uses Kelvin.
- BigDecimal / DECIMAL128 calculation and locale-aware display formatting are separated.
- English, Simplified Chinese, and Japanese string resources are present.
- Clipboard copy, clear, swap, and live conversion are implemented.
- Release signing reads four environment variables and does not silently fall back to the debug key.

## Known verification gaps

- No Gradle build has been run after the recent quality changes, including the boundary-interaction batch.
- Automated tests have been authored but not executed.
- No Debug or Release APK has been generated.
- No emulator or physical-device installation has been performed.
- Edge-to-edge behavior, locale keyboards, screen sizes, font scaling, and launcher icon need device verification.
- The local development machine's Java environment is intentionally left unchanged; validation is planned for the Mac mini M2 environment.

## First end-to-end acceptance

- [x] Default category is length.
- [x] Default units are meter → centimeter.
- [x] Input is wired to the conversion engine.
- [x] Result is formatted with the target unit symbol.
- [x] Copy action is implemented.
- [ ] On a running app, confirm 1 m displays 100 cm.
- [ ] Confirm clipboard contains `100 cm`.
- [ ] Run the regression suite.

## Next verification commands

Run from the repository root in a JDK 17 / Android SDK environment:

```sh
./gradlew testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

Then verify APK metadata and signing with Android SDK build tools, install on emulator/device, and complete the acceptance checklist in `docs/TEST_PLAN.md`.

**Implementation status is not the same as release acceptance. Build, tests, APK generation/signing, and device verification remain pending.**