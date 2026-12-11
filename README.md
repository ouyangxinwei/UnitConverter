# UnitConverter

A native Android unit conversion application built with **Kotlin + Android XML Views**.

The project is developed directly on the `main` branch. The priority is fast, practical implementation with a clear engineering structure and staged delivery. Test execution may be deferred by explicit project decision, but skipped tests are never reported as passed.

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
| Gradle wrapper | 8.9 |
| JVM target | 17 |
| Application ID | `com.ouyangxinwei.unitconverter` |
| Initial categories | Length, weight/mass, area, temperature |
| Initial unit count | 23 |
| Localization | English, Simplified Chinese, Japanese |
| Database / network in V1.0 | Not required |
| Development branch | `main` |

## Implemented functionality

- Four conversion categories and a centralized catalog of 23 units.
- Linear unit conversion through category base units.
- Temperature conversion through Kelvin, including absolute-zero validation.
- Decimal input parsing and locale-aware result formatting.
- Real-time conversion, source/target swapping, and input clearing.
- Copy formatted result and target unit symbol to the clipboard.
- English, Simplified Chinese, and Japanese string resources.
- Local JVM unit tests for conversion, parsing, formatting, and catalog integrity.
- Configurable release signing through environment variables.

## Build requirements

- JDK 17.
- Android SDK Platform 35 and Android Build Tools.
- Android Gradle Plugin 8.7.3 (resolved by Gradle).
- Gradle Wrapper 8.9 (included in the repository).

## Build a Debug APK

Windows:

```bat
gradlew.bat :app:assembleDebug
```

macOS / Linux:

```sh
./gradlew :app:assembleDebug
```

Output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Run automated unit tests

Windows:

```bat
gradlew.bat testDebugUnitTest
```

macOS / Linux:

```sh
./gradlew testDebugUnitTest
```

## Build a Release APK

The release build is configured to remain unsigned unless all four signing environment variables are provided. See the [Release and APK Build Guide](docs/RELEASE_GUIDE.md) for keystore creation, signing, verification, and installation steps.

Build command:

```sh
./gradlew :app:assembleRelease
```

Release output directory:

```
app/build/outputs/apk/release/
```

Do not distribute an unsigned APK. Never commit a release keystore or signing password.

## First end-to-end workflow

1. Launch the app.
2. Select the Length category.
3. Select meter (m) as the source unit.
4. Select centimeter (cm) as the target unit.
5. Enter `1`.
6. Display `100 cm` immediately.
7. Copy the result.

## Project documentation

- [Project specification](docs/PROJECT_SPECIFICATION.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Development roadmap](docs/DEVELOPMENT_ROADMAP.md)
- [Unit definitions](docs/UNIT_DEFINITIONS.md)
- [Test and acceptance plan](docs/TEST_PLAN.md)
- [Development status](docs/DEVELOPMENT_STATUS.md)
- [Release and APK build guide](docs/RELEASE_GUIDE.md)

## Current verification status

The source implementation and release preparation have been committed. However, the Gradle build, automated tests, APK generation, signing, emulator launch, and physical-device installation have not yet been verified. See [development status](docs/DEVELOPMENT_STATUS.md) for the current checklist.
