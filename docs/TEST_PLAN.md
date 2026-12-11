# Test and Acceptance Plan

## Current execution decision

Implementation speed remains the priority. Test execution may be deferred temporarily, but every test must remain marked as not run until it is actually executed.

- Automated tests are local JVM tests where possible.
- Do not claim a test passed without an execution result.
- Build, emulator, and physical-device verification are separate acceptance items.

## 1. Automated unit tests

Test source: `app/src/test/java/com/ouyangxinwei/unitconverter/`

### Conversion engine
- Common length, weight, area, and temperature examples.
- Every catalog unit converted to itself.
- Every same-category source/target pair round-tripped back to the original value within a defined precision tolerance.
- Positive, negative, and zero linear values.
- Absolute zero accepted and below absolute zero rejected in Celsius, Fahrenheit, and Kelvin.
- Negative temperatures above absolute zero, including -40 °C / -40 °F.
- Cross-category conversions rejected.

### Input parser
- Integers, decimals, signs, whitespace, and scientific notation.
- Locale decimal separator, including comma-decimal locales.
- Reject grouping separators to avoid locale ambiguity.
- Distinguish incomplete typing states (sign-only, decimal-only, and unfinished exponent) from malformed values.
- Reject malformed values, empty values, and overlong input.
- Reject scientific-notation exponents whose absolute value exceeds 1000.

### Result formatter
- Trailing zero removal.
- HALF_UP rounding.
- Negative-zero normalization.
- Locale-aware grouping and decimal symbols.
- Very large values remain in ordinary decimal notation and are grouped according to locale.

### Unit catalog
- Unique unit IDs.
- Every category has a valid base unit in that category.
- All 23 initial units are represented.

### ViewModel state and workflow
- Default category and unit pair are length, meter → centimeter.
- Input converts through the real conversion engine.
- Swapping source and target recalculates without losing the input.
- Changing category keeps the input and applies the new category's defaults.
- Invalid input clears the result and disables copy.
- Locale decimal input is parsed and converted.
- Intermediate input clears any stale result, disables copy, and shows a neutral hint.
- A later valid input restores the conversion result.
- Temperature errors remain invalid after swapping units until the input is corrected.
- Repeated category changes preserve the input, select the new category's defaults, and recalculate consistently.

## 2. Input and keyboard behavior

- Confirm the decimal keyboard is shown.
- Confirm the Done action is available.
- Confirm negative and decimal values can be entered.
- Confirm locale decimal separator matches parser behavior.
- Confirm the EditText prevents input beyond 64 characters.
- Confirm Clear is disabled for empty input and enabled after typing.
- Confirm incomplete input while typing displays a neutral continuation hint, clears stale output, and disables Copy.
- Confirm malformed input displays an error, not the neutral incomplete-input hint.

Input policy: decimal separator follows the active app locale. Grouping separators are deliberately not accepted in the input field; formatted output may still use locale grouping.

## 3. UI and interaction verification

- Category switching and unit list refresh.
- Source and target selection.
- Unit selectors show localized names and symbols in both collapsed and dropdown states.
- Real-time conversion.
- Swap units.
- Clear input.
- Copy result, including target symbol.
- Copy disabled for empty or invalid input.
- Correct empty, incomplete, and error states; incomplete input is neutral, errors are distinct, and successful feedback remains distinct.
- Long formatted results and unit symbols remain readable on narrow screens.
- Activity recreation retains ViewModel state.
- Small screen, landscape, and larger font/display scaling.

## 4. Edge-to-edge and device compatibility

- Android 14 and Android 15.
- Gesture navigation and three-button navigation.
- Display cutout / camera hole devices.
- Top and bottom content remains clear of system bars.
- Scroll behavior and keyboard resize behavior.

## 5. Localization

- English: `app/src/main/res/values/strings.xml`.
- Simplified Chinese: `app/src/main/res/values-zh/strings.xml`.
- Japanese: `app/src/main/res/values-ja/strings.xml`.
- Verify resource keys match and translated labels fit the screen.
- Verify decimal keyboard and decimal separator behavior for each locale.

## 6. Release verification

- Build Debug and Release variants.
- Verify APK package ID, version code, and version name.
- Verify Release signing with `apksigner`.
- Install and launch on an emulator.
- Install and launch on at least one physical device.
- Verify the launcher icon and app label.
- Perform a regression pass after final changes.

## 7. Acceptance reporting

| Item | Allowed status |
|---|---|
| Implementation | Not started / In progress / Done |
| Test execution | Not run / Deferred / Passed / Failed |
| Device verification | Not run / Deferred / Passed / Failed |
| Acceptance | Pending / Accepted / Rework required |

No test is considered passed until its execution result is available.