# PY Fare Calculator

A native Android classroom teaching app built with **Kotlin**, **Jetpack Compose**, **Room**, and **MVVM** for calculating fares along a sample subset of the MRT Putrajaya Line (PY).

> **Important Disclaimer:** Every fare in this app is **sample teaching data, not official operator fares**. All seeded `Fare` records are explicitly flagged with `is_sample_teaching_data = true` and labeled throughout the UI.

## Features

- **Room Local Database (`Station` & `Fare`)** pre-populated with **10 Putrajaya Line stations** (`PY01 Kwasa Damansara` to `PY41 Putrajaya Sentral`) and **135 sample teaching fare rows** (45 canonical station pairs × 3 fare categories).
- **Three Fare Categories:**
  - **Cash Token** (`CASH_TOKEN`)
  - **Stored-Value Card** (`STORED_VALUE_CARD`)
  - **Concession** (`CONCESSION`)
- **Integer Sen Money Storage:** All monetary amounts are stored strictly as `Int` sen (`100 sen = RM 1.00`) in Room and converted to `RM X.XX` using pure integer arithmetic in `MoneyFormatter` to avoid floating-point rounding drift.
- **Standalone `FareCalculator` Domain Class:** Completely decoupled from Android, Room, and Compose UI so business logic can be unit tested directly on the JVM. Handles:
  - Normal forward lookups (`PY01 → PY41`)
  - Reversed lookups (`PY41 → PY01`) over canonically stored pairs
  - Same-station journeys (`0 sen` / `RM 0.00` teaching rule)
  - Unknown-station validation with unrecognized code reporting
  - Missing fare row handling (`FareNotFound`)
  - Whitespace trimming and case-insensitive station code matching
- **Material 3 Compose UI (MVVM):**
  - Origin and destination dropdowns (`ExposedDropdownMenuBox`) with a quick swap action
  - Interactive fare type selector cards
  - Boarding-ticket style result card showing RM readout, integer sen value, lookup direction, stop count, 3-way fare comparison, and explicit sample data disclaimer
  - Interactive horizontal Putrajaya Line station schematic
  - Sample Fare Table modal bottom sheet with station filter chips
  - Supports light/dark mode and edge-to-edge display with adaptive centered layout

## Architecture

```
com.example
├── AppContainer.kt               # Manual dependency injection container
├── PyFareApplication.kt          # Application class owning AppContainer
├── MainActivity.kt               # Edge-to-edge entry point
├── model/
│   └── FareType.kt               # CASH_TOKEN, STORED_VALUE_CARD, CONCESSION
├── data/
│   ├── local/
│   │   ├── Station.kt            # Room entity (stations)
│   │   ├── Fare.kt               # Room entity (fares, amount_sen as Int)
│   │   ├── Converters.kt         # Room TypeConverter for FareType
│   │   ├── StationDao.kt         # Reactive Flow queries & suspend insert
│   │   ├── FareDao.kt            # Reactive Flow queries & suspend insert
│   │   ├── PyFareDatabase.kt     # RoomDatabase with pre-population callback
│   │   └── SeedData.kt           # 10 PY stations + deterministic sample fares
│   └── repository/
│       └── FareRepository.kt     # Repository abstracting DAOs + idempotent seeding
├── domain/
│   ├── FareCalculator.kt         # Pure Kotlin fare engine (separate from UI)
│   └── MoneyFormatter.kt         # Exact integer sen -> RM formatter
└── ui/
    ├── FareCalculatorUiState.kt  # Sealed UI state (Loading, Ready, Error)
    ├── FareCalculatorViewModel.kt# MVVM ViewModel collecting Room Flows
    ├── FareCalculatorScreen.kt   # Adaptive screen scaffold
    ├── components/               # HeroHeader, RouteSelectorCard, FareTypeSelector,
    │                             # FareResultTicket, LinePreviewStrip, SampleFareTableSheet
    └── theme/                    # Putrajaya Line Material 3 theme, colors & fonts
```

## Sample Teaching Fare Formula

Only canonical station pairs (`origin.sequenceOrder < destination.sequenceOrder`) are stored in Room so that reversed journeys exercise `FareCalculator`'s symmetric fallback lookup.

For stop step distance `d = destination.sequenceOrder - origin.sequenceOrder`:

- **Cash Token:** `120 + (d - 1) * 50` sen (`RM 1.20` – `RM 5.20`)
- **Stored-Value Card:** `110 + (d - 1) * 40` sen (`RM 1.10` – `RM 4.30`)
- **Concession:** `((cashTokenSen + 10) / 20) * 10` sen (50% rounded to nearest 10 sen)

## Seeded Putrajaya Line Stations

| Code | Station | Area |
|------|---------|------|
| PY01 | Kwasa Damansara | Sungai Buloh |
| PY04 | Sungai Buloh | Sungai Buloh |
| PY09 | Sri Damansara Sentral | Sri Damansara |
| PY13 | Kampung Batu | Kuala Lumpur North |
| PY17 | Titiwangsa | City Centre |
| PY20 | Ampang Park | City Centre |
| PY21 | Persiaran KLCC | KLCC |
| PY23 | Tun Razak Exchange | TRX |
| PY24 | Chan Sow Lin | Cheras |
| PY41 | Putrajaya Sentral | Putrajaya |

## Running Tests

Run the local JUnit unit tests (including normal, reversed, same-station, unknown-station, money formatting, and seed validation tests):

```bash
./gradlew :app:testDebugUnitTest
```

## CI / CD (GitHub Actions) & Release APK

Workflows use the latest Node 24–compatible major action versions:
`actions/checkout@v7`, `actions/setup-java@v6`, `android-actions/setup-android@v4`, `gradle/actions/setup-gradle@v6`, `actions/upload-artifact@v6`, and `softprops/action-gh-release@v3`.

### `release/` Folder

- `release/py-fare-calculator-debug.apk` — Pre-built installable APK containing **sample teaching data only** (not official fares).
- `release/checksums.sha256` — SHA-256 digest for verifying APK integrity (`sha256sum -c checksums.sha256`).
- `release/README.md` — Distribution and install notes.

### Continuous Integration — `.github/workflows/ci.yml`

Runs automatically on pushes and pull requests to `main`/`master` (plus manual dispatch):

1. Cancels superseded runs on the same branch/PR.
2. Sets up JDK 21 (Temurin) with problem matcher enabled, Android SDK, and Gradle caching.
3. Prepares `debug.keystore` from `debug.keystore.base64` (with a `keytool` fallback).
4. Runs `./gradlew :app:testDebugUnitTest` and uploads test reports as an artifact.
5. Runs `./gradlew :app:lintDebug` and uploads the HTML lint report.
6. Builds the debug APK (`:app:assembleDebug`), verifies its ZIP integrity, generates `checksums.sha256`, and uploads `py-fare-calculator-debug-apk`.

### Continuous Delivery — `.github/workflows/cd.yml`

Runs on version tag pushes (`v*`) or manually via **Actions → Android CD Release → Run workflow**:

1. Runs the JUnit unit test suite as a quality gate.
2. Builds `release/py-fare-calculator-debug.apk`.
3. If all three signing secrets are configured in **Settings → Secrets and variables → Actions**, also decodes the upload keystore and builds a signed `release/py-fare-calculator-release.apk`:
   - `RELEASE_KEYSTORE_BASE64` — Base64-encoded `.jks` upload keystore
   - `STORE_PASSWORD` — Keystore password
   - `KEY_PASSWORD` — Key password (alias: `upload`)
4. Generates `release/checksums.sha256` for all APKs, uploads the release bundle artifact, and publishes a **GitHub Release** attaching the APK(s) and checksum file with auto-generated release notes.
