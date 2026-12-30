[![CI](https://github.com/bosankus/Compose-Weatherify/actions/workflows/ci.yml/badge.svg)](https://github.com/bosankus/Compose-Weatherify/actions/workflows/ci.yml)
[![Dependency Updates](https://github.com/bosankus/Compose-Weatherify/actions/workflows/check-dependency-updates.yml/badge.svg)](https://github.com/bosankus/Compose-Weatherify/actions/workflows/check-dependency-updates.yml)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/dda6430161e146518704730d9916dba7)](https://www.codacy.com/gh/bosankus/Compose-Weatherify/dashboard?utm_source=github.com&utm_medium=referral&utm_content=bosankus/Compose-Weatherify&utm_campaign=Badge_Grade)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.20-7F52FF?style=flat&logo=kotlin&logoColor=white)
![AGP](https://img.shields.io/badge/AGP-9.4.1-3DDC84?style=flat&logo=android&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.6.1-02303A?style=flat&logo=gradle&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?style=flat&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Min%20SDK-28%20(Pie)-3DDC84?style=flat&logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-arm64%20%2B%20Simulator-000000?style=flat&logo=apple&logoColor=white)
![Version](https://img.shields.io/badge/Version-1.1-0078D4?style=flat)

# Weatherify

A production-grade **Kotlin Multiplatform** weather app built with **Clean Architecture** and
**MVI**. One shared Kotlin core serves an **Android** app drawn with Jetpack Compose
(`:app:androidApp`), an **iOS** app drawn with SwiftUI (`:app:iosApp`), and a **Wear OS** companion
(`:app:wearApp`). It shows real-time weather, air quality, saved places and an on-device AI summary,
with multi-language support and an in-app premium upgrade.

[![Download APK](https://img.shields.io/badge/Download%20Latest%20APK-22272E.svg?style=for-the-badge&logo=android&logoColor=47954A)](https://github.com/bosankus/Compose-Weatherify/releases/latest)

---

## Features

| Category            | Details                                                                                                                                                         |
|---------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Weather**         | Current conditions, hourly and daily forecast, and weather alerts, shown from the local cache first (`:feature:home`)                                           |
| **Air Quality**     | Real-time AQI with pollutant details (`:feature:home`)                                                                                                          |
| **AI Summary**      | Short forecast summary generated on the device: Gemini Nano through ML Kit on Android, Apple Foundation Models on iOS 26+. Hidden where the device has no model |
| **Places**          | Saved places, place search and a map (`:feature:home`, `:feature:finder`)                                                                                       |
| **Location**        | GPS with a recent-fix shortcut, a timeout and one retry (`DeviceLocationClient` / `IosLocationClient`)                                                          |
| **Photo backdrops** | Unsplash photos behind the home and sign-in screens                                                                                                             |
| **Multi-language**  | English, Bengali (বাংলা), Hindi (हिन्दी), Kannada (ಕನ್ನಡ), Malayalam (മലയാളം), Tamil (தமிழ்), Telugu (తెలుగు), Hebrew (עברית) (`:feature:language`)                            |
| **Account**         | Sign-in, profile photo and account deletion. Tokens are DPoP-bound to a hardware-backed key (Android Keystore / Secure Enclave)                                 |
| **Premium**         | In-app purchase through Razorpay on Android and iOS (`:feature:payment`)                                                                                        |
| **Notifications**   | Firebase Cloud Messaging on Android and iOS                                                                                                                     |
| **Remote Config**   | Server-driven feature flags for the home experience (Android and iOS)                                                                                           |
| **In-App Updates**  | Google Play update prompts (`InAppUpdateManager`, Android only)                                                                                                 |
| **Wear OS**         | Current weather, hourly dial, week view and alerts, synced from the phone over the Wearable Data Layer                                                          |
| **Theming**         | Material 3, dynamic color, dark and light mode on Android                                                                                                       |

### Visual effects and Android versions

The Android UI uses the Compose 1.13 blur APIs. Each effect has a plain fallback, so nothing is
hidden on older devices.

| Effect                                                   | Where                                     | Needs               | On older versions           |
|----------------------------------------------------------|-------------------------------------------|---------------------|-----------------------------|
| Progressive blur (`Modifier.blur` with `BlurRadiusSpec`) | Lower part of the home and sign-in photos | Android 13 (API 33) | The photo stays sharp       |
| Blur behind dialogs (`blurBehindDialogProperties()`)     | Log out and delete account dialogs        | Android 12 (API 31) | The usual dimmed background |

---

## Module Architecture

The app hosts are thin: they choose Koin modules, pass in platform config and host the root UI.
Almost everything else is a **Kotlin Multiplatform (KMP)** module
(`org.jetbrains.kotlin.multiplatform` + `com.android.kotlin.multiplatform.library`) compiled for
Android, `iosArm64` and `iosSimulatorArm64`.

**Apps**

| Module             | What it is                                                                                                                                      |
|--------------------|-------------------------------------------------------------------------------------------------------------------------------------------------|
| `:app:androidApp`  | Phone app. `WeatherifyApplication` starts Koin, `MainActivity` hosts `AppNavigation(...)`. Also holds FCM, in-app updates and Razorpay checkout |
| `:app:iosApp`      | Builds the static `ComposeApp` framework and the Xcode project around it. The UI is **all SwiftUI**; no Compose screen is hosted on iOS         |
| `:app:wearApp`     | Wear OS companion (Wear Compose Material 3 + Navigation 3). The phone fetches, the watch displays                                               |
| `:automotive`      | Android Automotive experiment that lists nearby parking from OpenStreetMap. Standalone: it does not use the shared core yet                     |
| `:baselineprofile` | Baseline profile generator and startup benchmark for `:app:androidApp`                                                                          |

**Shared modules**

| Module               | What it holds                                                                            |
|----------------------|------------------------------------------------------------------------------------------|
| `:feature:home`      | Weather, air quality, alerts, places map, nearby events, AI summary, account photo       |
| `:feature:settings`  | Settings, profile, account deletion, premium plan sheet                                  |
| `:feature:auth`      | Sign-in, `AuthViewModel`, daily backdrop photo                                           |
| `:feature:payment`   | Orders, payment verification, premium status                                             |
| `:feature:finder`    | Saved locations and place search                                                         |
| `:feature:language`  | Language picker and locale switching                                                     |
| `:navigation`        | Navigation 3 host, tabs and permission flows (used by Android)                           |
| `:routing`           | `@Serializable` route keys                                                               |
| `:common-ui`         | Theme, toast, shimmer, in-app web view, shared modifiers                                 |
| `:network`           | Ktor client, API services, auth and DPoP                                                 |
| `:storage`           | Room, DataStore, encrypted token storage                                                 |
| `:token-storage-api` | Interfaces only (`TokenStorage`, `DpopKey`), so `:network` does not depend on `:storage` |
| `:analytics`         | Analytics events and error reporting                                                     |

```mermaid
graph TD
   ANDROID["🟦 :app:androidApp\nJetpack Compose"]
   IOS["🍎 :app:iosApp\nSwiftUI via SKIE"]
   WEAR["⌚ :app:wearApp\nWear Compose"]
   NAV[":navigation"]
   ROUTING[":routing"]
   HOME[":feature:home"]
   SETTINGS[":feature:settings"]
   AUTH[":feature:auth"]
   PAYMENT[":feature:payment"]
   FINDER[":feature:finder"]
   LANGUAGE[":feature:language"]
   COMMON[":common-ui"]
   NETWORK[":network"]
   STORAGE[":storage"]
   TOKENS[":token-storage-api"]

    ANDROID --> NAV
    IOS --> NAV
   WEAR --> NETWORK
   WEAR --> STORAGE
   NAV --> ROUTING
    NAV --> HOME
    NAV --> SETTINGS
    NAV --> AUTH
    NAV --> PAYMENT
   NAV --> FINDER
    NAV --> LANGUAGE
   HOME --> FINDER
   HOME --> COMMON
    HOME --> NETWORK
    HOME --> STORAGE
   SETTINGS --> PAYMENT
   SETTINGS --> COMMON
   SETTINGS --> NETWORK
   AUTH --> COMMON
   AUTH --> NETWORK
    PAYMENT --> NETWORK
    PAYMENT --> STORAGE
   FINDER --> COMMON
   FINDER --> NETWORK
   FINDER --> STORAGE
   LANGUAGE --> COMMON
   NETWORK --> TOKENS
   STORAGE --> TOKENS
```

> Left out to keep the graph readable: `:analytics`, which most modules use; the phone hosts' direct
> dependencies on the feature and core modules; and `:automotive` and `:baselineprofile`, which use no
> shared module.

**Dependency injection** is **Koin** everywhere. On Android, `WeatherifyApplication.initKoin()`
lists the modules. On iOS, `startWeatherifyKoin()` in `Koin.kt` lists the same shared modules plus
the Swift-backed ones (Foundation Models, push tokens).

**How SwiftUI reaches the shared code:** each iOS screen has one controller in its feature's
`iosMain` (`HomeScreenController`, `SettingsScreenController`, `LanguageScreenController`,
`LoginScreenController`). It owns the shared ViewModels and exposes one UI
state. [SKIE](https://skie.touchlab.co/) turns that `StateFlow` into a Swift `AsyncSequence`.

---

## Project Structure

```text
Compose-Weatherify/
├── app/
│   ├── androidApp/                         — Android phone app
│   │   └── src/main/java/bose/ankush/weatherify/
│   │       ├── WeatherifyApplication.kt    — starts Koin, Crashlytics, notification channels
│   │       ├── base/                       — in-app updates, logging, FCM
│   │       ├── di/                         — app-level Koin modules (keys, push, notifications)
│   │       └── presentation/MainActivity.kt
│   ├── iosApp/
│   │   ├── project.yml                     — XcodeGen source of truth for the Xcode project
│   │   ├── KotlinMultiplatformLinkedPackage/ — generated Swift package that links Firebase and Razorpay
│   │   ├── src/iosMain/kotlin/             — Koin.kt, AppSession.kt, Razorpay bridge, account pushes
│   │   ├── iosApp/                         — SwiftUI app: Home/, Login/, Settings/, AI/, Push/
│   │   └── NotificationService/            — extension that adds pictures to notifications
│   └── wearApp/                            — Wear OS app
├── automotive/                             — Android Automotive experiment
├── baselineprofile/                        — baseline profile generator and startup benchmark
├── feature/                                — auth, finder, home, language, payment, settings
├── navigation/  routing/  common-ui/       — shared UI and navigation
├── network/  storage/  token-storage-api/  — shared data layer
├── analytics/
├── config/                                 — detekt rules and per-module baselines
├── docs/blog/                              — articles about this codebase
└── gradle/libs.versions.toml               — every version, including SDK levels
```

> `iosApp.xcodeproj` is generated by XcodeGen and is not checked in.
> See [Setup & Installation](#setup--installation).

**Further reading**

- [Taking a 4-year-old Android app to Kotlin Multiplatform](docs/blog/kmp-core-architecture.md)
- [KMP in practice, Part 6: Wear OS on a shared core](docs/blog/part-6-wear-os.md)

---

## Clean Architecture

Features are split into three layers with dependencies pointing **inward**. `:feature:home`,
`:feature:finder` and `:feature:payment` have a full `domain/` + `data/` split: repository
interfaces and use cases on one side, implementations and mappers on the other. `:feature:settings`
and `:feature:auth` have a small `domain/` package and use the repositories in `:network`.

Presentation is unidirectional: an `Intent` goes in, the ViewModel exposes one `State`, and one-shot
events leave as an `Effect`. Home and settings also put every state change through a pure `Reducer`,
which runs as a plain `commonTest`.

```mermaid
graph LR
    subgraph Presentation["🎨 Presentation Layer"]
       UI["Jetpack Compose (Android)\nSwiftUI + screen controllers (iOS)"]
       VM["Shared ViewModels\n(HomeViewModel, SettingsViewModel\nAuthViewModel, PaymentViewModel...)"]
       UI -- " Intents " --> VM
       VM -- " State (StateFlow) " --> UI
    end

    subgraph Domain["🧠 Domain Layer"]
       UC["Use Cases\n(ObserveHomeWeather, SummarizeWeather\nGetSavedLocationsUseCase\nCreateOrderUseCase, VerifyPaymentUseCase...)"]
       REPO_IF["Repository Interfaces\n(WeatherRepository, FinderRepository, PaymentRepository)"]
        UC --> REPO_IF
    end

    subgraph Data["💾 Data Layer"]
       REPO_IMPL["Repository Impls + Mappers"]
    end

    subgraph External["🌐 External Sources"]
        NET[":network\nKtor + Androidplay Weather API"]
       DB[":storage\nRoom + DataStore"]
    end

    VM -- "calls" --> UC
    REPO_IF -. "implemented by" .-> REPO_IMPL
    REPO_IMPL --> NET
    REPO_IMPL --> DB
```

---

## Navigation (Navigation 3)

Android navigation lives in **`:navigation`** and runs on **Jetpack Navigation 3**.
`AppNavigation.kt` builds the `entryProvider` and `AppNavHost` renders it with `NavDisplay`.
`AppNavigator` keeps one back stack per top-level route. Route keys are `@Serializable` `NavKey`s in
`:routing`, so features never import each other's screens. `MainActivity` passes the screen content
in through small factory interfaces such as `HomeTabContentFactory`.

The home screen has its own tab bar with three pages: **Home**, **Map** and **Hub** (settings).

```mermaid
graph TD
   Login["LoginScreen\n(:feature:auth)"] -->|signed in| Home
   subgraph HomeRoute["HomeRoute"]
      Home["Home\nweather, air quality, alerts"]
      Map["Map\nsaved places and search"]
      Hub["Hub\n(SettingsFeatureRoute — :feature:settings)"]
      Home --- Map
      Map --- Hub
   end
   Hub -->|language row, Android 13+| Language["LanguageRoute\n(LanguageScreen — :feature:language)"]
   Hub -.->|language row, older versions| SystemSettings["System settings"]
   Hub -->|premium| Payment["Plan sheet, then Razorpay checkout\n(no route)"]
```

- Signed out, `MainActivity` shows `LoginScreen` instead of `AppNavigation`.
- `SavedLocationsRoute` and `SettingsRoute` also exist as top-level routes.
- Terms and Privacy open in `InAppWebView` (`:common-ui`), which is a composable and not a route.
- Location and notification permissions are asked for in one dialog (`PermissionsDialog`), backed by
  `expect`/`actual` code in `:navigation`'s `platform/` package.

**iOS** does not use this host. `ContentView.swift` moves between splash, sign-in and home, and
SwiftUI handles the pages from there. `:navigation` still compiles for iOS and carries a basic
`AppNavHost` stand-in.

---

## Data Flow

```text
Androidplay Weather API (https://data.androidplay.in)
       │  JSON (Ktor + Kotlinx Serialization)
       ▼
  :network models
       │  NetworkToStorageMapper
       ▼
  :storage (Room) ───────────►  Wear OS app (Android, over the Data Layer)
       │  WeatherMapper
       ▼
  Domain models
       │
       ▼
  ObserveHomeWeather — one Flow: cached forecast first, then the network result
       │
       ▼
  HomeViewModel — HomeAction → HomeReducer → HomeState
       │
       ├──►  Jetpack Compose (Android)
       └──►  HomeScreenController → SwiftUI (iOS)
```

---

## Tech Stack

Versions below are taken from `gradle/libs.versions.toml` (and the Gradle Wrapper for the Gradle distribution) as of `develop`.

### Build

| Tool                         | Version   | Purpose                                   |
|------------------------------|-----------|-------------------------------------------|
| Kotlin                       | `2.4.20`  | Language + KMP / Compose compiler plugins |
| Android Gradle Plugin        | `9.4.1`   | Android / KMP Android library builds      |
| Gradle                       | `9.6.1`   | Build system (Wrapper)                    |
| KSP                          | `2.3.9`   | Kotlin Symbol Processing (Room)           |
| Compose Multiplatform plugin | `1.13.0`  | Shared Compose UI and resources           |
| SKIE                         | `0.10.15` | Swift-friendly API for the iOS framework  |

### UI

| Library                               | Version      | Purpose                                                |
|---------------------------------------|--------------|--------------------------------------------------------|
| Jetpack Compose BOM                   | `2026.12.00` | Declarative UI framework (Android)                     |
| Compose Multiplatform                 | `1.13.0`     | Compose UI and resources in the shared modules         |
| Material 3 (CMP)                      | `1.13.0`     | Design system and dynamic theming (`cmp-material3`)    |
| SwiftUI                               | —            | The whole iOS UI                                       |
| Wear Compose                          | `1.6.2`      | Wear OS UI (Material 3, foundation, Navigation 3)      |
| Navigation 3 (`androidx.navigation3`) | `1.1.7`      | Type-safe back stack, `NavDisplay` and `entryProvider` |
| Lifecycle ViewModel Nav3              | `2.11.0`     | ViewModel scoping for Nav3 entries                     |
| Coil 3                                | `3.6.3`      | Image loading                                          |
| Lottie Compose                        | `6.7.1`      | Weather animations on Wear OS                          |
| Splash Screen API                     | `1.2.0`      | Android splash screen                                  |

### Architecture & DI

| Library                   | Version  | Purpose                                 |
|---------------------------|----------|-----------------------------------------|
| Koin                      | `4.2.2`  | Dependency injection on Android and iOS |
| Kotlin Coroutines         | `1.11.0` | Async work, `StateFlow` and `Flow`      |
| Lifecycle ViewModel (KMP) | `2.11.0` | Shared ViewModels                       |

### Networking

| Library               | Version  | Purpose                                        |
|-----------------------|----------|------------------------------------------------|
| Ktor Client           | `3.6.0`  | HTTP client (OkHttp on Android, Darwin on iOS) |
| Kotlinx Serialization | `1.11.0` | JSON parsing                                   |

### Local Storage

| Library                 | Version | Purpose                                                                                              |
|-------------------------|---------|------------------------------------------------------------------------------------------------------|
| Room                    | `2.8.5` | Weather cache on Android and iOS. Needs 2.7+ to generate Kotlin under the KMP Android library plugin |
| SQLite (bundled driver) | `2.7.1` | SQLite driver for Room on iOS                                                                        |
| DataStore Preferences   | `1.2.1` | Key-value settings, including location preferences                                                   |
| Kotlinx DateTime        | `0.8.0` | Multiplatform date and time                                                                          |
| Encrypted token storage | —       | EncryptedSharedPreferences on Android, Keychain on iOS                                               |

### Firebase

Android uses the Firebase BOM `34.19.0`. iOS uses `firebase-ios-sdk` `12.4.0` through Swift Package
Manager.

| SDK                    | Android | iOS                                               |
|------------------------|---------|---------------------------------------------------|
| Analytics              | ✅      | ✅                                                |
| Remote Config          | ✅      | ✅                                                |
| Cloud Messaging        | ✅      | ✅ (Swift, plus a notification service extension) |
| Crashlytics            | ✅      | — (`NoOpErrorReporter`)                           |
| Performance Monitoring | ✅      | —                                                 |

### On-device AI

| Library                 | Version       | Purpose                                  |
|-------------------------|---------------|------------------------------------------|
| ML Kit GenAI Prompt     | `1.0.0-beta4` | Gemini Nano on supported Android devices |
| Apple Foundation Models | —             | iOS 26+ with Apple Intelligence          |

### iOS tooling

- **Swift Package Manager** brings in Firebase and Razorpay. The packages Kotlin needs are declared
  with `swiftPMDependencies {}` in the Gradle build files of `:analytics`, `:feature:home` and
  `:app:iosApp`.
- **XcodeGen** generates `iosApp.xcodeproj` from `app/iosApp/project.yml`.

### Testing & quality

| Library                 | Version  | Purpose                      |
|-------------------------|----------|------------------------------|
| `kotlin.test`           | `2.4.20` | Shared tests in `commonTest` |
| Kotlinx Coroutines Test | `1.11.0` | Testing flows and ViewModels |
| JUnit 4                 | `4.13.2` | Android host tests           |
| Spotless                | `8.10.3` | Formatting (ktlint)          |
| Detekt                  | `1.23.8` | Static analysis              |

### Other

| Library                       | Version  | Purpose                                                      |
|-------------------------------|----------|--------------------------------------------------------------|
| Razorpay Checkout             | `1.6.41` | Payments on Android. iOS uses `razorpay-pod` through SwiftPM |
| Google Play In-App Update     | `2.1.0`  | Update prompts                                               |
| Google Play Location          | `21.4.0` | Fused location provider                                      |
| Google Play Services Wearable | `20.0.1` | Phone to watch sync                                          |
| Timber                        | `5.0.1`  | Logging                                                      |
| LeakCanary                    | `2.14`   | Memory leak detection (debug)                                |

---

## Screens

```text
Android — MainActivity                      iOS — ContentView (SwiftUI)
├── LoginScreen                             ├── SplashView
└── AppNavigation                           ├── LoginView
    ├── Home                                └── HomeView
    │   ├── Home   weather, AQI, alerts         ├── WeatherPage
    │   ├── Map    saved places, search         ├── PlacesPage
    │   └── Hub    settings, profile, premium   └── SettingsPage
    └── LanguageScreen (Android 13+)                └── LanguagePage
```

---

## Testing Status

There are close to 300 tests, almost all of them in shared code.

| Module                                                    | What is covered                                                | Runs on            |
|-----------------------------------------------------------|----------------------------------------------------------------|--------------------|
| `:feature:home`                                           | Reducers, use cases, mappers, places, AI prompt, account photo | Android host (JVM) |
| `:feature:settings`, `:feature:auth`, `:feature:language` | Settings state, sign-in backdrop, language matching            | Android host (JVM) |
| `:network`                                                | Auth, token refresh, DPoP, repositories                        | iOS simulator      |
| `:storage`                                                | Entity mapping, Room migration, Secure Enclave key             | iOS simulator      |

```bash
# JVM tests
./gradlew :feature:home:testAndroidHostTest :feature:settings:testAndroidHostTest :feature:auth:testAndroidHostTest :feature:language:testAndroidHostTest
```

```bash
# iOS simulator tests (macOS only)
./gradlew :network:iosSimulatorArm64Test :storage:iosSimulatorArm64Test
```

Known gaps:

- `:network` and `:storage` tests need a Mac, so the Linux CI job does not run them.
- `:feature:payment`, `:feature:finder`, `:app:androidApp` and `:app:wearApp` have no tests.
- There are no UI tests on either platform. `:automotive` has only the template tests.

---

## Setup & Installation

### Android

**Prerequisites**

- A version of Android Studio that supports Android Gradle Plugin 9.4
- Android SDK Platform **37.1** (`sdkmanager "platforms;android-37.1"`). Compose 1.13 needs the 37.1
  minor release; plain API 37 is not enough
- JDK 17 (JDK 21 is used by CI)

**Steps**

1. **Clone the repo**
   ```bash
   git clone https://github.com/bosankus/Compose-Weatherify.git
   cd Compose-Weatherify
   ```

2. **Add `google-services.json`** to `app/androidApp/` (from the Firebase console). The build fails
   without it.

3. **Add your keys (optional).** Create `secrets.properties` in the project root. It is gitignored;
   without it the build uses the placeholders in `secrets.defaults.properties`, and photo backdrops
   and payments won't work.
   ```properties
   RAZORPAY_KEY="..."
   UNSPLASH_ACCESS_KEY="..."
   ```

4. **Build & run**
   ```bash
   ./gradlew :app:androidApp:assembleDebug
   # or just hit Run in Android Studio, module ":app:androidApp"
   ```

> **Minimum Android version:** API 28 (Android 9) on phones, API 30 on Wear OS, API 29 for
> `:automotive`
> **Compile SDK:** 37.1 · **Target SDK:** 37

### iOS

**Prerequisites**
- macOS with Xcode (latest stable)
- [XcodeGen](https://github.com/yonaskolb/XcodeGen) (`brew install xcodegen`)

**Steps**

1. **Check `app/iosApp/iosApp/GoogleService-Info.plist`.** To use your own Firebase project, replace
   it with your file.

2. **Generate the Xcode project**
   ```bash
   cd app/iosApp && xcodegen generate
   ```

3. **Open it and run the `iosApp` scheme**
   ```bash
   open iosApp.xcodeproj
   ```
   Xcode fetches the Swift packages the first time. Every build also runs
   `./gradlew :app:iosApp:embedAndSignAppleFrameworkForXcode`, so there is no separate Gradle step.

If you change a `swiftPMDependencies {}` block, regenerate the linked package from the project root:

```bash
./gradlew :app:iosApp:integrateLinkagePackage
```

> **Minimum iOS version:** 16.0. Intel simulators (`iosX64`) are not supported, because Compose
> Multiplatform stopped publishing that target at `1.11.0`.

---

## Code Quality

All style/lint versions and rules come from `gradle/libs.versions.toml` and `config/detekt.yml`,
applied consistently across every subproject from the root `build.gradle.kts`. Existing detekt
findings are recorded per module in [`config/detekt-baselines`](config/detekt-baselines/README.md),
so only new ones fail the build.

| Task                   | What it does                                                                                  |
|------------------------|-----------------------------------------------------------------------------------------------|
| `spotlessCheckAll`     | Checks Kotlin/ktlint formatting across all modules (no changes made)                          |
| `detektAll`            | Runs static analysis across all modules (no changes made)                                     |
| `codeCheck`            | `spotlessCheckAll` + `detektAll` — the full audit, matches CI's `lint` job                    |
| `spotlessApplyAll`     | Auto-formats Kotlin/ktlint across all modules                                                 |
| `detektAllAutoCorrect` | Auto-corrects the subset of detekt rules that support it                                      |
| `codeFormat`           | `spotlessApplyAll` + `detektAllAutoCorrect` — the full auto-fix, matches CI's formatting step |
| `detektBaselineAll`    | Regenerates the detekt baselines after a cleanup or rule change                               |

Before opening a PR, format everything:

```bash
./gradlew codeFormat
```

Then check the result:

```bash
./gradlew codeCheck
```

---

## CI/CD

`.github/workflows/ci.yml` runs on every PR and on pushes to `develop`, on Ubuntu (Android only;
there is no macOS/iOS job yet):

- **`build`** — JDK 21, Android SDK 37.1, `./gradlew build`; uploads the debug APK and publishes the
  test results
- **`lint`** — runs `codeFormat` (auto-commits formatting fixes), then `codeCheck` (Spotless + Detekt)

Both jobs need the `GOOGLE_SERVICES_JSON` and `UNSPLASH_SECRET` repository secrets.

`.github/workflows/check-dependency-updates.yml` runs weekly, executes the `dependencyUpdates` (ben-manes) task, and opens a GitHub issue if outdated dependencies are found.

---

## Contributing

Contributions are very welcome!

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Run `./gradlew codeFormat` and then `./gradlew codeCheck` before committing
   (see [Code Quality](#code-quality))
4. Commit using the project convention:
   ```text
   feat|fix|refactor|migrate|update: short description
   ```
5. Push and open a Pull Request against **`develop`**

CI builds the project and runs Spotless/Detekt checks on every PR (see [CI/CD](#cicd)).

---

## What's Next

- **iOS parity** — Crashlytics and Performance Monitoring are Android only, and there is no iOS CI
  job yet.
- **Test coverage** — add tests for payments and saved locations, run the `:network` and `:storage`
  tests in CI, and add UI tests.
- **Module boundaries** — `:feature:home` depends on `:feature:finder`, and `:feature:settings` on
  `:feature:payment`. Both should go through small contract modules like `:token-storage-api`.
- **Wear OS companion** — the app and phone sync work; product scope and store readiness are still
  to be decided.
- **Automotive** — move `:automotive` onto the shared core and decide what it should show.
- **Widgets** — a Glance home screen widget on Android and a WidgetKit one on iOS.
- **Release automation** — release builds, Play Store internal track and TestFlight.
- **Accessibility pass** — descriptions, touch targets, TalkBack and VoiceOver on both platforms.

See the [open pull requests](https://github.com/bosankus/Compose-Weatherify/pulls) for work in
progress.

---

## License

This project is licensed under the [MIT License](LICENSE).
