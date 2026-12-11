# Test and Acceptance Plan

## Current execution decision

The project owner has explicitly prioritized development speed and authorized temporarily skipping test execution.

This means:

- Do not block initial implementation on running the full test suite.
- Keep code structured so the conversion engine can be tested independently.
- Keep the test plan and acceptance criteria documented.
- Record tests as **not run / deferred** when they have not been executed.
- Never describe deferred tests as passed.

## 1. Business logic verification

When test execution resumes, cover at least:

### Length

- 1 m = 100 cm.
- 1 km = 1000 m.
- 1 in = 2.54 cm.
- Reverse conversions return the expected value.

### Weight

- 1 kg = 1000 g.
- 1 lb = 0.45359237 kg.
- 1 oz = 28.349523125 g.

### Area

- 1 m² = 10000 cm².
- 1 ha = 10000 m².
- 1 acre = 4046.8564224 m².

### Temperature

- 0 °C = 32 °F.
- 100 °C = 212 °F.
- 0 °C = 273.15 K.
- 32 °F = 0 °C.
- Values below absolute zero are rejected or marked invalid.

## 2. Input validation

Verify:

- Empty input.
- Leading and trailing whitespace.
- Negative values where supported.
- Decimal values.
- Zero.
- Very large and very small values.
- Invalid characters.
- Incomplete decimal input while typing.
- Locale-specific decimal separator behavior.
- Overflow and non-finite results.

## 3. UI and interaction verification

Verify:

- Category switching.
- Source and target unit selection.
- Real-time conversion.
- Swap units.
- Clear input.
- Copy result.
- Correct empty and error states.
- Keyboard behavior and screen rotation where applicable.

## 4. Device and release verification

Before a stable release:

- Build Debug and Release variants.
- Install and launch on an emulator.
- Install and launch on at least one physical device.
- Check supported Android API level and screen sizes.
- Verify the signed APK can be installed.
- Perform a regression pass after final changes.

## 5. Acceptance reporting

Every phase should record:

| Item | Allowed status |
|---|---|
| Implementation | Not started / In progress / Done |
| Test execution | Not run / Deferred / Passed / Failed |
| Device verification | Not run / Deferred / Passed / Failed |
| Acceptance | Pending / Accepted / Rework required |

The current project initialization commit does not claim that any application tests have passed.
