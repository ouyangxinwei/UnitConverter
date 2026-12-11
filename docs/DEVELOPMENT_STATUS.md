# Development Status

Last updated: 2026-12-11

## Project baseline

- Repository: `ouyangxinwei/UnitConverter`
- Main branch: `main`
- Platform: Android
- Language: Kotlin
- UI: XML Views
- Minimum SDK: API 24
- Compile / target SDK: 35 / 35
- Android Gradle Plugin: 8.7.3
- Kotlin plugin: 2.0.21
- Gradle wrapper: 8.9
- JVM target: 17
- Development priority: speed and practical implementation
- Delivery approach: staged implementation and acceptance
- Test execution: temporarily deferred by owner instruction

## Phase tracking

| Phase | Scope | Status | Notes |
|---|---|---|---|
| Phase 0 | Project initialization | Implemented; verification pending | Project scaffold and wrapper committed. Build and device launch not yet verified. |
| Phase 1 | Unit domain model | Implemented; verification pending | Four categories and centralized 23-unit catalog committed. |
| Phase 2 | Conversion engine | Implemented; verification pending | Linear and temperature conversion, input parsing, result model, and display formatting committed. |
| Phase 3 | Basic UI | Implemented; verification pending | Category/unit selectors, numeric input, live result, error feedback, and unit swap committed. |
| Phase 4 | Core interactions | Implemented; verification pending | Clipboard copy, clear input, disabled copy state for invalid/empty input, and feedback committed. |
| Phase 5 | Quality, localization, compatibility | Implemented; verification pending | JVM unit tests, English/Chinese/Japanese resources, and keyboard/layout refinements committed. |
| Phase 6 | Release and handover | Preparation implemented; verification pending | Release build configuration, environment-based signing, release guide, README, and security ignores committed. No APK generated or signed yet. |

## Phase 1 — Unit domain model

- [x] Four categories: length, weight/mass, area, temperature.
- [x] Stable unit IDs and canonical base-unit IDs.
- [x] Unit definitions separate from presentation labels.
- [x] Central catalog containing 23 units.
- [ ] Build and runtime verification pending.

## Phase 2 — Conversion engine

- [x] Linear conversion through each category's canonical base unit.
- [x] Temperature conversion through Kelvin.
- [x] Reject cross-category conversion.
- [x] Reject temperatures below absolute zero.
- [x] Decimal input parser separated from calculation.
- [x] Raw result separated from display formatting.
- [x] DECIMAL128 calculation and configurable display rounding (default 8 fraction digits).
- [x] Engine has no Android UI dependency.
- [ ] Compilation and numerical verification pending.
- [ ] Unit tests not run (deferred).

Implementation files:
- `domain/converter/ConversionEngine.kt`
- `domain/converter/ConversionException.kt`
- `domain/converter/ConversionResult.kt`
- `domain/converter/ConversionFormatter.kt`
- `domain/validator/ConversionInputParser.kt`

## Phase 3 — Basic conversion screen

- [x] Category selector for length, weight/mass, area, and temperature.
- [x] Source and target unit selectors populated from `UnitCatalog`.
- [x] Numeric input and live conversion result.
- [x] Validation and conversion error messages.
- [x] Source/target swap interaction.
- [ ] Build, emulator, and device verification pending.

## Phase 4 — Core interactions

- [x] Copy formatted result and target unit symbol to Android clipboard.
- [x] Show copy-success feedback.
- [x] Disable copy for empty or invalid input.
- [x] Clear input and reset the result state.
- [ ] Build and runtime verification pending.

## Phase 5 — Quality, localization, and compatibility

### Automated test implementation

- [x] Add JUnit 4 local JVM test dependency.
- [x] Conversion engine tests: length, weight, area, temperature, absolute zero, invalid category.
- [x] Input parser tests: decimal, sign, whitespace, exponent, malformed values.
- [x] Formatter tests: rounding, trailing zeros, negative zero, locale symbols.
- [x] Unit catalog tests: unique IDs, valid base units, all 23 entries.
- [ ] Execute unit tests and record actual results (deferred).
- [ ] Debug/Release build verification (deferred).

### Localization and UI refinement

- [x] English default resources.
- [x] Simplified Chinese resources.
- [x] Japanese resources.
- [x] Set numeric input IME action to Done.
- [x] Use system Spinner backgrounds to preserve native dropdown indicators.
- [x] Keep the screen scrollable for smaller displays.
- [ ] Verify translations and text fit on real devices.
- [ ] Verify small screen, landscape, and font scaling.

### Known limitations

- Decimal input contract currently accepts a dot (.) as decimal separator; comma-decimal input is not supported.
- UI and localization behavior have not yet been verified on devices.
- Unit tests have been authored but not executed.

## Phase 6 — Release and APK preparation

### Build configuration

- [x] Confirm application ID: `com.ouyangxinwei.unitconverter`.
- [x] Confirm version name/code: `1.0.0` / `1`.
- [x] Keep Debug build using the Android Gradle Plugin's debug signing key.
- [x] Configure Release build type.
- [x] Add optional release signing via `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD`.
- [x] Keep Release unsigned when signing values are not all supplied; never fall back to the debug key.
- [x] Keep minification and resource shrinking disabled until verified.
- [x] Ignore local keystore files and generated release outputs.
- [x] Document keystore generation, signing, APK verification, and installation in `docs/RELEASE_GUIDE.md`.
- [x] Refresh README build and release instructions.
- [ ] Generate Debug APK.
- [ ] Generate signed Release APK.
- [ ] Verify signature, package ID, and version metadata.
- [ ] Install and launch on emulator and physical device.

### Security and release notes

- Release signing secrets must remain outside the repository.
- The release keystore must be backed up securely.
- An unsigned Release APK is for build verification only and must not be distributed.
- No APK or keystore has been generated or uploaded by this phase.

## First end-to-end workflow

- [x] Length category defaults to meter → centimeter.
- [x] Input is connected to the conversion engine.
- [x] Result is formatted and displayed with the target symbol.
- [x] Copy action is implemented.
- [ ] Confirm 1 m displays 100 cm on a running app.
- [ ] Confirm clipboard contains `100 cm`.
- [ ] Run regression tests.

## Verification status

**Build, automated test execution, APK generation/signing, emulator, and physical-device verification are pending.** No unexecuted test is claimed as passed. Source implementation through Phase 6 release preparation has been committed, but compilation and behavior must be confirmed in a suitable JDK 17 / Android SDK environment.

## Immediate next actions

1. When the Mac mini M2 is available, run `./gradlew testDebugUnitTest`, `./gradlew :app:assembleDebug`, and `./gradlew :app:assembleRelease`.
2. Follow `docs/RELEASE_GUIDE.md` to create a private release keystore and configure the four signing environment variables.
3. Verify the signed APK with `apksigner`, inspect package/version metadata, and install it on a device.
4. Verify the first workflow: 1 m → 100 cm → copy `100 cm`.
5. Check Chinese, Japanese, and English display, keyboard behavior, screen sizes, and font scaling.
6. Resolve failures before accepting the V1.0 release.

## Constraints and decisions

- Keep development on `main`.
- No database or network dependency for V1.0.
- Keep conversion logic outside the UI.
- Temperature conversions use Kelvin as the intermediate scale.
- Calculation precision and display rounding remain separate.
- Tests may be deferred temporarily, but never mark unexecuted tests as passed.
