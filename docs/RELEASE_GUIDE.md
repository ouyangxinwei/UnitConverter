# Release and APK Build Guide

## 1. Current application identity

| Item | Value |
|---|---|
| Application ID | `com.ouyangxinwei.unitconverter` |
| Namespace | `com.ouyangxinwei.unitconverter` |
| Version name | `1.0.0` |
| Version code | `1` |
| Minimum Android | API 24 / Android 7.0 |
| Compile / target SDK | 35 / 35 |
| JVM target | 17 |
| Output format | APK |

For every subsequent release, increase `versionCode`. Update `versionName` to the user-visible version. Do not reuse a version code for a different published binary.

The launcher icon is defined in `app/src/main/res/drawable/ic_launcher.xml` and referenced by the application manifest. Verify its appearance on legacy and current Android launchers before distribution.

## 2. Build variants

### Debug APK

Debug builds use the Android Gradle Plugin's debug signing key automatically. They are for development and installation testing, not public distribution.

Windows:

```bat
gradlew.bat :app:assembleDebug
```

macOS / Linux:

```sh
./gradlew :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

### Release APK

Release builds have minification and resource shrinking disabled for the initial V1.0 release candidate. Keep them disabled until the project has been built and regression-tested.

If release signing variables are absent, `:app:assembleRelease` creates an **unsigned** release APK. If all four signing variables are supplied, Gradle signs the APK with the configured release key.

Build:

Windows:
```bat
gradlew.bat :app:assembleRelease
```

macOS / Linux:
```sh
./gradlew :app:assembleRelease
```

Expected output directory: `app/build/outputs/apk/release/`.

## 3. Release signing

Configure these environment variables outside the repository:

- `RELEASE_STORE_FILE`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

Do not commit keystores, signing property files, passwords, or generated release APKs. Keep a secure backup of the release keystore.

## 4. Verify APK

Use Android SDK build tools:

```sh
apksigner verify --verbose --print-certs app-release.apk
aapt dump badging app-release.apk
```

Check package ID, version code/name, signing certificate, and supported SDK metadata. An unsigned Release APK is for build verification only and must not be distributed.

## 5. Install and acceptance

```sh
adb install -r app-release.apk
adb shell monkey -p com.ouyangxinwei.unitconverter 1
```

Complete `docs/TEST_PLAN.md`, including the 1 m → 100 cm → copy 100 cm workflow, locale input, edge-to-edge layout, and supported device checks.

## 6. Current verification status

Release configuration and documentation are implemented. No APK has yet been built, signed, installed, or accepted. Complete these steps in a JDK 17 / Android SDK environment before distribution.
