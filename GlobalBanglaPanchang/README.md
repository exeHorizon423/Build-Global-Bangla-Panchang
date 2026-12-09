# Global Bangla Panchang

A Bengali calendar, Hindu Panchang and multilingual global calendar for Android, written in Kotlin with Jetpack Compose and Material 3. Everything is calculated on the device. There is no server, no account and no internet permission.

[![Build APK](../../actions/workflows/build.yml/badge.svg)](../../actions/workflows/build.yml)

| | |
|---|---|
| Package | `app.globalbangla.panchang` |
| Version | 1.0.0 (versionCode 1) |
| minSdk / targetSdk | 26 (Android 8.0) / 34 |
| Language / UI | Kotlin 2.0.20, Jetpack Compose, Material 3 |
| Storage | Room (SQLite), SharedPreferences |
| Background work | WorkManager |
| License | MIT |

---

## Table of contents

1. [Features](#features)
2. [How it works](#how-it-works)
3. [Permissions](#permissions)
4. [Build instructions](#build-instructions)
5. [GitHub Actions (CI)](#github-actions-ci)
6. [Signing a release](#signing-a-release)
7. [Installing the APK](#installing-the-apk)
8. [Project structure](#project-structure)
9. [Accuracy and limitations](#accuracy-and-limitations)
10. [Privacy](#privacy)
11. [Troubleshooting](#troubleshooting)
12. [Contributing and license](#contributing-and-license)

---

## Features

- **Bengali calendar.** 12 Bengali months with a West Bengal mode (astronomical rule) and a Bangladesh mode (fixed Gregorian month starts). Bengali year = Gregorian year - 593.
- **Hindu Panchang.** Tithi, Amavasya, Purnima, Ekadashi, Pradosh, nakshatra, yoga, karana, plus sunrise, sunset, moonrise and moonset for the chosen city (Kolkata by default).
- **Festivals computed, not hardcoded per year.** 27 festivals (Poila Boishakh, Durga Puja days, Kali Puja, Diwali, Lakshmi Puja, Saraswati Puja, Dol, Rath Yatra, Janmashtami, Shivaratri and more). Each shows name, date, month, description, tithi, countdown and the calculation reference.
- **Range 1793 - 2593** with year selectors.
- **Device calendar integration** (optional): read events from your phone calendar and add festivals to it.
- **Notifications** for Amavasya, Purnima, Ekadashi, Kali Puja, Durga Puja and other festivals, on the day, 1 day, 2 days or 1 week before, at a time you choose.
- **Languages.** A catalogue of 153 ISO 639 languages with native names and right-to-left support. The interface is fully translated for English, Bengali, Hindi, Spanish and Arabic. Every other language falls back to English, and the app tells you so.
- **Offline.** Calculated data is cached in Room. Nothing needs a network.
- **Themes.** Light (warm cream and saffron), Dark, or follow system.

## How it works

### Astronomy engine (`engine/`)

| File | Role |
|---|---|
| `Astro.kt` | Julian day, Delta-T (Espenak and Meeus polynomials), Sun and Moon longitude (Meeus series), Lahiri and Fagan-Bradley ayanamsa, rise/set solving |
| `Panchang.kt` | Tithi, nakshatra, yoga, karana, `Place` list, daily `DayPanchang` |
| `Bengali.kt` | Bengali months and years for West Bengal and Bangladesh rules |
| `Festivals.kt` | Festival definitions and year indexer |

Core definitions:

- **Tithi** = (Moon longitude - Sun longitude) / 12 degrees. Nakshatra and yoga use 27 equal segments. Karana is half a tithi.
- **Sidereal longitude** = tropical longitude - ayanamsa (Lahiri by default, Fagan-Bradley optional).
- **Lunar months** follow the Amanta system. A month is named by the Sun's sidereal sign at the new moon that starts it. Adhika (leap) months are detected and skipped for festival placement.
- **West Bengal months** start on the civil day (IST) after the sidereal sankranti. **Bangladesh months** use the fixed civil starts of the revised Bangladesh calendar (14 Apr, 15 May, 15 Jun, 16 Jul, 16 Aug, 16 Sep, 17 Oct, 16 Nov, 16 Dec, 15 Jan, 14 Feb, 15 Mar).

### Which day does a tithi belong to?

A tithi can start and end at any time, so every festival has a rule saying which civil day owns it: `SUNRISE`, `MORNING`, `MIDDAY`, `AFTERNOON`, `PRADOSH` (sunset + 72 min) or `NIGHT`. If the rule finds no day, the engine falls back to sunrise, then to the day the tithi begins. The method and source are shown inside the app (Settings > Panchang Calculation Method).

### App layers

```
UI (Compose screens) -> AppVm (ViewModel) -> Repo -> engine + Room + Prefs
                                          \-> system (Calendar Provider, permissions, notifications)
```

### Notifications

`ReminderWorker` (WorkManager) runs about once a day, looks ahead through the computed events and posts a notification on channel `reminders` for the groups you enabled. Android may deliver it a little after the chosen time. Reminders are created on the device only.

### Device calendar

`DeviceCalendar.kt` uses Android's Calendar Provider to read events and to write festival events into your phone calendar. The in-app Panchang and festival calendar work **without** this permission.

## Permissions

The manifest declares exactly three permissions:

```xml
<uses-permission android:name="android.permission.READ_CALENDAR" />
<uses-permission android:name="android.permission.WRITE_CALENDAR" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

There is **no** INTERNET, location, contacts, camera, microphone or storage permission.

| Permission | Why | Where the app asks | Where you can change it later |
|---|---|---|---|
| `READ_CALENDAR` | Show your phone's events beside the Panchang | Settings > **Calendar Permissions** > *Allow calendar access* (an explanation dialog appears first) | Android Settings > Apps > Global Bangla Panchang > Permissions > Calendar |
| `WRITE_CALENDAR` | Add festivals to your phone calendar | Same prompt as above (Android groups read and write into one Calendar permission) | Same place |
| `POST_NOTIFICATIONS` (Android 13+) | Show festival and tithi reminders | Settings > **Notification Settings** when you switch reminders on | Android Settings > Apps > Global Bangla Panchang > Notifications |

Details you may need:

- **Runtime only.** Nothing is requested at install or first launch. The permission prompt appears only when you use the related feature.
- **Settings > Calendar Permissions** shows three rows: *Read Device Calendar*, *Write Device Calendar* and *Permission Status*, plus an **Open Android App Settings** button.
- **If you tap "Don't allow" twice**, Android stops showing the prompt. The app detects this ("Blocked in Android settings") and the **Open Android App Settings** button takes you to the right page. Enable Calendar there, come back and the status updates.
- **Android 12 and lower** do not have a notification permission; reminders work without a prompt.
- **Library-added permissions.** WorkManager adds `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK` and `ACCESS_NETWORK_STATE`, and AndroidX adds an internal `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. These are normal (non-dangerous) install-time permissions, never shown as prompts. They do not give the app internet access.

## Build instructions

### Requirements

| Tool | Version |
|---|---|
| JDK | 17 |
| Android SDK | Platform 34, Build-Tools 34.0.0 |
| Gradle | 8.9 (via the wrapper or Android Studio) |
| Android Gradle Plugin | 8.5.2 |
| Kotlin / KSP | 2.0.20 / 2.0.20-1.0.25 |

### Option A: Android Studio (easiest)

1. Install Android Studio (Koala or newer) with JDK 17.
2. `File > Open` and choose this folder. Let Gradle sync; Studio creates the Gradle wrapper and `local.properties` for you.
3. Create a signing key once (see [Signing a release](#signing-a-release)), or run the **debug** variant instead.
4. Run on a device/emulator, or `Build > Build Bundle(s) / APK(s) > Build APK(s)`.

### Option B: command line

```bash
# 1. Point Gradle at your SDK
echo "sdk.dir=$ANDROID_HOME" > local.properties

# 2. Create the Gradle wrapper once (needs Gradle 8.9 installed), then commit it if you like
gradle wrapper --gradle-version 8.9

# 3. Create a keystore for the release build (once)
keytool -genkeypair -keystore app/release.keystore -alias gbp -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass android-gbp -keypass android-gbp -dname "CN=Global Bangla Panchang, O=Self-signed, C=IN"

# 4. Build
./gradlew assembleRelease
```

The APK is written to `app/build/outputs/apk/release/app-release.apk`.

For a quick unsigned-key-free build use `./gradlew assembleDebug` (output in `app/build/outputs/apk/debug/`).

### Option C: Google Colab

A single Colab notebook that installs everything and builds the APK with Runtime > Run all was used to produce the first builds. It is not required for the GitHub workflow.

### Build configuration notes

- Signing is read from environment variables: `GBP_KEYSTORE`, `GBP_STORE_PASS`, `GBP_KEY_ALIAS`, `GBP_KEY_PASS`. Defaults: `app/release.keystore`, alias `gbp`, password `android-gbp`.
- Minification is off (`isMinifyEnabled = false`) to keep the build simple and the stack traces readable.
- Lint does not block release builds.
- `android:allowBackup="false"`: app data is not included in Android cloud backups.

## GitHub Actions (CI)

The workflow is `.github/workflows/build.yml`. It runs on every push to `main`, on pull requests, on tags starting with `v`, and manually (Actions tab > *Build APK* > *Run workflow*).

Jobs:

1. **validate-engine** runs `tools/validate_engine.py`, a Python mirror of the Kotlin engine checked against published dates (50 festival dates for 2022-2025, Poila Boishakh 2022-2025 and a reference new moon). The build stops if any date differs.
2. **build** sets up JDK 17, the Android SDK and Gradle 8.9, prepares a signing key, runs `gradle assembleRelease`, verifies the APK (`apksigner verify`, `aapt2 dump badging`, `aapt2 dump permissions`) and uploads it.

Where to get the APK:

- **Any run:** Actions > the run > **Artifacts** > `GlobalBanglaPanchang-apk`.
- **Release:** push a tag and the APK is attached to a GitHub Release automatically:

  ```bash
  git tag v1.0.0
  git push origin v1.0.0
  ```

No setup is needed for the first run. Without secrets, CI signs with a throw-away self-signed key, which is fine for testing and sideloading.

### Using your own keystore in CI (recommended for releases)

1. Create a keystore: `keytool -genkeypair -v -keystore my-release.jks -alias myalias -keyalg RSA -keysize 2048 -validity 10000`
2. Encode it: `base64 -w0 my-release.jks` (macOS: `base64 -i my-release.jks`).
3. In GitHub: **Settings > Secrets and variables > Actions > New repository secret**. Add:

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | the base64 text from step 2 |
| `ANDROID_KEYSTORE_PASSWORD` | keystore password |
| `ANDROID_KEY_ALIAS` | `myalias` |
| `ANDROID_KEY_PASSWORD` | key password |

4. Re-run the workflow. The log line `signing=your-keystore` confirms it was used.

Back up your keystore somewhere safe. If you lose it you cannot publish updates under the same signature.

## Signing a release

- A self-signed key is enough to install on your own devices.
- Google Play needs your own upload key. Use the secrets above or Play App Signing. Play also expects an `.aab`; run `gradle bundleRelease` for that.
- Never commit `*.keystore` or `*.jks`. The `.gitignore` already blocks them.

## Installing the APK

1. Download `GlobalBanglaPanchang.apk` to your phone.
2. Open it. Android asks you to allow installs from that source (browser or file manager). Allow it for that app only: Settings > Apps > Special app access > Install unknown apps.
3. Tap Install. If Play Protect warns about an unknown developer (normal for a self-signed APK), choose *Install anyway*.
4. On first launch pick a language, then answer the **Calendar Language** dialog (*OK* keeps your language, *Convert to English* switches to English).

Or with adb: `adb install -r GlobalBanglaPanchang.apk`

## Project structure

```
.
├── .github/workflows/build.yml     CI: validate engine, build, verify, upload, release
├── tools/validate_engine.py        Python mirror of the engine + published-date checks
├── build.gradle.kts                plugin versions
├── settings.gradle.kts             repositories (Google, Maven Central)
├── gradle.properties
└── app/
    ├── build.gradle.kts            SDK levels, signing, dependencies
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/                    theme, colors, adaptive icon, notification icon
        └── java/app/globalbangla/panchang/
            ├── engine/             Astro, Panchang, Bengali, Festivals
            ├── data/               Room (Db), Prefs, Repo
            ├── system/             DeviceCalendar, Permissions, Notify (WorkManager)
            ├── i18n/               Languages (153), Names, Strings + en/bn/hi/es/ar tables
            ├── ui/                 Theme, App, Home, CalendarScreen, Festivals, DayDetail, Settings
            ├── AppVm.kt
            └── MainActivity.kt
```

Dependencies: Compose BOM 2024.09.00, Material 3, material-icons-core, Activity Compose 1.9.2, Lifecycle 2.8.5, Room 2.6.1 (KSP), WorkManager 2.9.1. No analytics, ads or networking libraries.

## Accuracy and limitations

- The engine is checked against published West Bengal festival dates for **2022-2025** (50/50 match) and the app marks **1950-2050** as the validated range. Years from 1793 to 2593 are computed with the same method, but outside the validated range no accuracy claim is made.
- Printed *Surya Siddhanta* panjikas (for example Bishuddha Siddhanta or Gupta Press) use different rules and may differ by one day on some festivals. This app uses modern ephemeris-style calculation.
- Dates are for the selected city's sunrise and time zone. Changing the location can change a festival day.
- Only English, Bengali, Hindi, Spanish and Arabic UI text has translations, and those were not reviewed by native editors. Festival descriptions are in English.
- There are no online updates. Changes to calendar rules need a new app version.
- Do not use for religious observances where a precise authority matters (for example a vrata timing) without checking your local panjika.

## Privacy

- No network permission: the app cannot send data anywhere.
- No location permission: you pick a city from a built-in list.
- Calendar data is read only when you allow it and stays on the device.
- Settings and cached results are stored locally and are excluded from Android cloud backup.

## Troubleshooting

| Problem | Fix |
|---|---|
| `Keystore file ... not found` | Create `app/release.keystore` (see Option B step 3) or set `GBP_KEYSTORE`. |
| `SDK location not found` | Create `local.properties` with `sdk.dir=/path/to/Android/Sdk`, or set `ANDROID_HOME`. |
| `Unsupported class file major version` | Use JDK 17 (`java -version`). |
| Out-of-memory during build | Raise `org.gradle.jvmargs=-Xmx4g` in `gradle.properties`. |
| App says "Blocked in Android settings" | Open Android Settings > Apps > Global Bangla Panchang > Permissions > Calendar > Allow. |
| No reminders | Allow Notifications, turn on at least one reminder group, disable battery restrictions for the app (some phone makers delay background work). |
| CI fails in `validate-engine` | A festival date no longer matches the reference list in `tools/validate_engine.py`; check what changed in the engine. |

## Contributing and license

Issues and pull requests are welcome. Please run `python3 tools/validate_engine.py` before sending engine changes, and add reference dates when you add a festival. Licensed under the [MIT License](LICENSE).
