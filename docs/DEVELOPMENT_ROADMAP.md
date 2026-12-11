# Development Roadmap

## Delivery approach

The project uses complete engineering with staged delivery and acceptance. Development speed is the priority, but work should remain organized and buildable.

Work directly on `main`, as requested. Do not introduce mandatory PR or branch overhead for this project unless the owner changes the workflow.

Testing can be deferred temporarily to accelerate initial implementation. A skipped test is not a passed test. Keep test-related tasks visible in the status and acceptance documents.

## Phase 0 — Project initialization

Goals:

- Establish the Android project.
- Configure Kotlin, XML Views, Gradle, and minSdk 24.
- Confirm application ID, app name, and basic resources.
- Establish the source/resource structure.
- Add README and project documents.

Deliverables:

- Buildable Android project.
- App launches on an emulator.
- Debug APK can be generated.

Acceptance:

- Gradle sync and build succeed.
- App installs and opens.
- Repository structure is understandable.

## Phase 1 — Unit domain model

Goals:

- Define conversion categories.
- Define stable unit identifiers and unit metadata.
- Create initial unit catalogs for length, weight, area, and temperature.
- Define category base units and temperature conversion handling.

Deliverables:

- Domain models.
- Centralized unit definitions.

Acceptance:

- Unit IDs are unique.
- Categories expose their expected unit lists.
- Unit metadata is not duplicated in UI code.

## Phase 2 — Conversion engine

Goals:

- Implement linear conversion using a canonical base unit.
- Implement temperature conversion separately.
- Separate calculation results from formatted output.
- Handle invalid inputs and numeric boundaries.

Deliverables:

- Independent Kotlin conversion engine.
- Defined formatting and rounding behavior.

Acceptance:

- The first end-to-end conversion can call the real engine.
- Common conversion examples produce expected values.
- No Android UI dependency in the conversion rules.

Test execution may be deferred during the initial speed-focused pass, with verification recorded as pending.

## Phase 3 — Basic UI

Goals:

- Build the main XML layout.
- Add category selection.
- Add source and target unit selectors.
- Add numeric input and result presentation.

Deliverables:

- Basic functional conversion screen.

Acceptance:

- Unit lists reflect the selected category.
- Source and target units can be selected.
- Result area reflects the current conversion state.

## Phase 4 — Core interactions

Goals:

- Real-time conversion.
- Swap source and target.
- Clear input.
- Copy result.
- Show understandable empty/invalid input feedback.
- Set sensible default units per category.

Deliverables:

- Complete V1.0 core user workflow.

Acceptance:

- User can perform a conversion without leaving the main screen.
- Swap, clear, and copy work.
- Invalid input does not crash the application.

## Phase 5 — Quality, localization, and compatibility

Goals:

- Review numeric behavior and edge cases with repeatable JVM unit tests.
- Check keyboard and decimal input behavior.
- Check multiple screen sizes and font scaling.
- Add complete Chinese, Japanese, and English resources.
- Perform regression and device verification when testing resumes.
- Resolve release-blocking issues.

Deliverables:

- Local JVM tests for conversion, parsing, formatting, and catalog integrity.
- English, Simplified Chinese, and Japanese string resources.
- Refined keyboard action and scrollable layout.
- V1.0 release candidate after verification.

Acceptance:

- Automated test suite passes when executed.
- No known release-blocking issue.
- Verification status is recorded honestly.
- Localization resources are complete for the agreed languages.
- Small-screen, landscape, and font-scaling behavior is verified.

## Phase 6 — Release and handover

Goals:

- Configure distinct Debug and Release build behavior.
- Prepare optional private release signing through environment variables.
- Keep signing credentials and generated artifacts out of Git.
- Document keystore creation, APK build, signature verification, and installation.
- Verify app identity and version information.
- Update README and record known limitations.

Deliverables:

- Release build configuration with unsigned fallback when no release key is configured.
- Release and APK build guide.
- Updated README and development status.
- Signed APK after a private release keystore is configured and the build is verified.

Acceptance:

- Debug and Release APKs can be generated in a JDK 17 / Android SDK environment.
- A signed Release APK passes `apksigner verify`.
- Package ID and version metadata are correct.
- APK installs and launches on a supported device.
- Source can be rebuilt without committing signing credentials.
- Release notes and known issues are recorded.

Phase 6 preparation is implemented; build, signing, installation, and device verification remain pending.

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
