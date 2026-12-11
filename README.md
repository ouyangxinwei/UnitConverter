# UnitConverter

A native Android unit conversion application built with **Kotlin + Android XML Views**.

The project is developed directly on the `main` branch. The priority is fast, practical implementation with a clear engineering structure and staged delivery. During the initial development period, test execution may be deferred by explicit project decision; test plans and testable architecture remain part of the project.

## Project decisions

| Item | Decision |
|---|---|
| Repository | `ouyangxinwei/UnitConverter` |
| Application | Native Android |
| Language | Kotlin |
| UI | Android XML Views |
| Minimum Android version | Android 7.0 / API 24 |
| Compile / target SDK | 35 / 35 |
| Build | Gradle Kotlin DSL |
| Android Gradle Plugin | 8.7.3 |
| Kotlin plugin | 2.0.21 |
| JVM target | 17 |
| Architecture | Lightweight MVVM with clear layers |
| Initial scope | Length, weight, area, temperature |
| Database in V1.0 | Not required |
| Network in V1.0 | Not required |
| Development branch | `main` |
| Delivery approach | Complete engineering, staged delivery and acceptance |
| Initial test execution | Temporarily deferred to prioritize implementation speed |

## Current project state

The initial Android application module and launcher screen are now in the repository. The current screen is an initialization placeholder; conversion functionality has not been implemented yet.

### Open the project

1. Open the repository root in Android Studio.
2. Use JDK 17 for Gradle.
3. Install Android SDK Platform 35.
4. Allow Gradle sync to complete, then run the `app` configuration on an API 24+ emulator or device.

The first implementation pass does not include a Gradle wrapper yet. Use Android Studio's Gradle project import/configuration; wrapper generation and a verified build remain Phase 0 follow-up items.

## First end-to-end workflow

The first business workflow to implement is:

1. Launch the app.
2. Select the Length category.
3. Select meter (m) as the source unit.
4. Select centimeter (cm) as the target unit.
5. Enter `1`.
6. Display `100 cm` immediately.
7. Allow the result to be copied.

This workflow validates the essential path from UI input through validation and unit definitions to the conversion engine and result presentation.

## Planned documentation

- [Project specification and development plan](docs/PROJECT_SPECIFICATION.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Development roadmap and delivery rules](docs/DEVELOPMENT_ROADMAP.md)
- [Unit definitions](docs/UNIT_DEFINITIONS.md)
- [Test and acceptance plan](docs/TEST_PLAN.md)
- [Development status](docs/DEVELOPMENT_STATUS.md)

## Development principle

Implement a small, working end-to-end slice first. Expand categories and features only after the core workflow is in place. Keep conversion logic independent from Android UI, keep unit definitions centralized, and avoid premature infrastructure.

See the documents in `docs/` for the complete agreed baseline.
