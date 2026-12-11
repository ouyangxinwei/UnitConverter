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

When preparing a later app update, increase `versionCode` for every release. Update `versionName` to the user-visible version.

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

Output:

```
app/build/outputs/apk/debug/app-debug.apk
```

### Release APK

Release builds have minification and resource shrinking disabled for the initial V1.0 release candidate. Keep them disabled until the project has been built and regression-tested; enable optimization only as a separate, verified change.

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

Expected output directory:

```
app/build/outputs/apk/release/
```

Typical file names are `app-release-unsigned.apk` for an unsigned build and `app-release.apk` for a signed build.

## 3. Create a release keystore

Create the keystore outside the Git repository and keep a secure offline backup. Do not commit the keystore or its passwords.

Run the following command on a machine with JDK 17 installed. `keytool` will prompt for passwords and certificate details:

```sh
keytool -genkeypair -v \
  -keystore unitconverter-release.jks \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias unitconverter
```

Move the generated `unitconverter-release.jks` to a secure location. Losing the release key can prevent publishing updates under the same application identity. Never use the debug keystore as the production release key.

## 4. Configure signing for a local build

The Gradle build reads these environment variables:

| Variable | Meaning |
|---|---|
| `RELEASE_STORE_FILE` | Absolute path to the keystore file |
| `RELEASE_STORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_ALIAS` | Key alias |
| `RELEASE_KEY_PASSWORD` | Key password |

All four values must be present for Gradle to apply release signing. If one is missing, the release APK remains unsigned.

### macOS / Linux (current terminal session)

```sh
export RELEASE_STORE_FILE="$HOME/secure/unitconverter-release.jks"
export RELEASE_STORE_PASSWORD="your-keystore-password"
export RELEASE_KEY_ALIAS="unitconverter"
export RELEASE_KEY_PASSWORD="your-key-password"

./gradlew :app:assembleRelease
```

### Windows PowerShell (current terminal session)

```powershell
$env:RELEASE_STORE_FILE = "D:\AndroidKeys\unitconverter-release.jks"
$env:RELEASE_STORE_PASSWORD = "your-keystore-password"
$env:RELEASE_KEY_ALIAS = "unitconverter"
$env:RELEASE_KEY_PASSWORD = "your-key-password"

.\gradlew.bat :app:assembleRelease
```

Replace all example paths and password values with the actual local values. Do not save real passwords in tracked files, shell scripts, screenshots, issue comments, or chat messages. Clear the environment variables after building if the terminal session will remain open:

PowerShell:

```powershell
Remove-Item Env:RELEASE_STORE_FILE, Env:RELEASE_STORE_PASSWORD, Env:RELEASE_KEY_ALIAS, Env:RELEASE_KEY_PASSWORD
```

macOS / Linux:

```sh
unset RELEASE_STORE_FILE RELEASE_STORE_PASSWORD RELEASE_KEY_ALIAS RELEASE_KEY_PASSWORD
```

## 5. Verify the APK

Use Android SDK Build Tools' `apksigner` to verify a signed APK:

```sh
apksigner verify --verbose --print-certs app-release.apk
```

For an unsigned APK, signature verification is expected to fail; do not distribute it as a release.

Inspect package/version information with `aapt`:

```sh
aapt dump badging app-release.apk
```

Confirm the output includes:

- Package: `com.ouyangxinwei.unitconverter`
- Version code: `1`
- Version name: `1.0.0`
- Minimum SDK: `24`

Install a build on a connected test device:

```sh
adb install -r app-release.apk
```

After installation, launch the app and complete the regression checklist in [TEST_PLAN.md](TEST_PLAN.md).

## 6. Security rules

- Never commit `.jks`, `.keystore`, passwords, or signing properties.
- Never sign a production release with the debug key.
- Keep at least one secure backup of the release keystore and its recovery information.
- Do not share the keystore or passwords in repository issues, pull requests, or chat.
- If a signing secret is exposed, treat the key as compromised and follow the applicable key-rotation or app-store recovery process.

The repository `.gitignore` excludes common local keystore files and generated release outputs.

## 7. Release readiness checklist

- [ ] JDK 17 and Android SDK Platform 35 available.
- [ ] `./gradlew testDebugUnitTest` passes.
- [ ] `./gradlew :app:assembleDebug` succeeds.
- [ ] `./gradlew :app:assembleRelease` succeeds.
- [ ] Release APK is signed with the private release key.
- [ ] `apksigner verify` succeeds.
- [ ] Package ID and version metadata are correct.
- [ ] APK installs on a supported Android device.
- [ ] Main conversion workflow and clipboard behavior pass regression checks.
- [ ] English, Simplified Chinese, and Japanese UI are checked.
- [ ] Final APK and keystore backup are stored securely.

## 8. Current verification state

The repository contains release build configuration and this build procedure. No APK has yet been built, signed, installed, or verified. Those steps remain pending until a suitable JDK 17 and Android SDK environment is available.
