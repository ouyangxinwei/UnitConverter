# Test and Acceptance Plan

## Current execution decision

The project owner has prioritized implementation speed and authorized temporarily deferring test execution.

- Automated tests are implemented as local JVM tests where possible.
- Do not block implementation on running the full suite during this approved period.
- Record tests as **not run / deferred** until they are actually executed.
- Never describe deferred tests as passed.

## 1. Automated unit tests

Test source location: `app/src/test/java/com/ouyangxinwei/unitconverter/`

### Conversion engine

- Length: 1 m = 100 cm; 1 in = 2.54 cm.
- Weight: 1 kg = 1000 g.
- Area: 1 ha = 10000 m².
- Temperature: 0 °C = 32 °F; 0 °C = 273.15 K.
- Absolute zero is accepted; values below it are rejected.
- Cross-category conversions are rejected.

### Input parser

- Integers, decimals, signed values, surrounding whitespace, and scientific notation.
- Empty and whitespace-only values.
- Malformed decimals, repeated signs, alphabetic input, and comma decimal input.
- Current input contract uses a dot (.) as decimal separator.

### Result formatter

- Trailing zero removal.
- Configurable HALF_UP rounding.
- Negative-zero normalization.
- Locale-aware grouping and decimal symbols.

### Unit catalog

- Unique unit IDs.
- Every category has a valid base unit in that category.
- All 23 initial units are represented.

## 2. Input and keyboard behavior

- Confirm the decimal keyboard is shown for the input field.
- Confirm the Done action is available.
- Confirm negative and decimal values can be entered.
- Confirm incomplete input while typing displays a validation state without crashing.
- The parser currently accepts a dot (.) as the decimal separator. Localized comma-decimal entry is not supported in this release.

## 3. UI and interaction verification

- Category switching and unit list refresh.
- Source and target selection.
- Real-time conversion.
- Swap units.
- Clear input.
- Copy result, including target symbol.
- Copy disabled for empty or invalid input.
- Correct empty and error states.
- Small screen, landscape, and larger font/display scaling.

## 4. Localization

- Default English resources: `app/src/main/res/values/strings.xml`.
- Simplified Chinese resources: `app/src/main/res/values-zh/strings.xml`.
- Japanese resources: `app/src/main/res/values-ja/strings.xml`.
- Verify all resource keys exist in all three locales and labels fit the screen.

## 5. Device and release verification

Before a stable release:

- Build Debug and Release variants.
- Install and launch on an emulator.
- Install and launch on at least one physical device.
- Check minSdk 24 compatibility and current target SDK behavior.
- Verify the signed APK can be installed.
- Perform a regression pass after final changes.

## 6. Acceptance reporting

| Item | Allowed status |
|---|---|
| Implementation | Not started / In progress / Done |
| Test execution | Not run / Deferred / Passed / Failed |
| Device verification | Not run / Deferred / Passed / Failed |
| Acceptance | Pending / Accepted / Rework required |

No test is considered passed until its execution result is available.
