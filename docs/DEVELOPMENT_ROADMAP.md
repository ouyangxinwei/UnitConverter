# Development Roadmap

## Delivery approach

The project uses complete engineering with staged delivery and acceptance. Development speed is the priority, but work should remain organized and buildable.

Work directly on `main`, as requested. Do not introduce mandatory PR or branch overhead unless the owner changes the workflow.

Testing can be deferred temporarily to accelerate implementation. A skipped test is not a passed test. Keep test-related tasks visible in the status and acceptance documents.

## Phase 0 — Project initialization

Goals:
- Establish the Android project.
- Configure Kotlin, XML Views, Gradle, and minSdk 24.
- Confirm application ID, app name, and basic resources.
- Establish the source/resource structure.
- Add README and project documents.

Deliverables: Android project scaffold, launcher activity, and wrapper.

Acceptance: Gradle build, installation, and launch succeed.

## Phase 1 — Unit domain model

Goals:
- Define conversion categories and stable unit metadata.
- Create the initial catalogs for length, weight, area, and temperature.
- Define category base units and temperature handling.

Acceptance: IDs are unique, each category has a valid base unit, and metadata is centralized.

## Phase 2 — Conversion engine

Goals:
- Implement linear conversion through canonical base units.
- Implement temperature conversion through Kelvin.
- Separate calculation results from display formatting.
- Handle invalid input and numeric boundaries.

Acceptance: real engine produces expected common values and has no Android UI dependency.

## Phase 3 — Basic UI

Goals:
- Build the XML layout.
- Add category and unit selectors.
- Add numeric input and result presentation.

Acceptance: lists follow the selected category and the result reflects current selections.

## Phase 4 — Core interactions

Goals:
- Real-time conversion, swap, clear, and copy.
- Show understandable empty/invalid input feedback.
- Set sensible default units per category.

Acceptance: the complete V1.0 workflow works without leaving the main screen.

## Phase 5 — Quality, localization, and compatibility

Goals:
- Add repeatable JVM tests.
- Check keyboard and decimal input behavior.
- Check multiple screen sizes and font scaling.
- Add English, Simplified Chinese, and Japanese resources.

Acceptance: tests pass when executed, localization is complete, and device behavior is verified.

## Phase 6 — Release and handover

Goals:
- Configure Debug and Release build behavior.
- Prepare private release signing through environment variables.
- Keep credentials and generated artifacts out of Git.
- Document keystore creation, APK build, signature verification, and installation.

Acceptance: APKs build, signed Release APK passes signature verification, package/version metadata is correct, and installation/launch succeeds.

Phase 6 preparation is implemented; APK build, signing, and device verification remain pending.

## Phase 6.1 — V1.0 quality fixes

Implementation completed on `main`; verification remains pending.

- [x] Add a lightweight Lifecycle ViewModel and move screen state out of MainActivity.
- [x] Apply Android 15 edge-to-edge system-bar and display-cutout insets.
- [x] Parse decimal input using the active locale.
- [x] Reject ambiguous grouping separators.
- [x] Bound input length and scientific-notation exponent.
- [x] Add all-unit identity and same-category round-trip regression tests.
- [x] Add negative, zero, locale, and parser-boundary tests.
- [x] Add a launcher vector icon.
- [ ] Run JVM tests and Debug/Release builds.
- [ ] Verify Android 14/15 layouts, navigation modes, cutouts, keyboard, and localization.
- [ ] Generate and verify APKs.

## Feature expansion after V1.0

| Version | Planned scope |
|---|---|
| V1.1 | Volume, speed, time, digital storage |
| V1.2 | History and favorites |
| V2.0 | Currency conversion and online data refresh |

## Working rules

1. Implement a real vertical slice before broadening the feature set.
2. Keep each phase small enough to review.
3. Do not block implementation on tests during the explicitly approved fast-development period.
4. Do not claim tests passed unless they were run and passed.
5. Update the status document after meaningful implementation milestones.
6. Keep changes on `main`.
7. Do not expand scope without recording the reason and impact.
