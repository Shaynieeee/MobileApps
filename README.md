# NutriTrack

A small, offline-first calorie and macro tracker built with modern Jetpack
Compose. Food is searched through the Open Food Facts Search-a-licious API,
logged locally with Room, and summarised for the current day.

## Status

This repository contains a complete, runnable scaffold. It builds successfully
with `./gradlew assembleDebug`, and all 14 unit tests pass (`./gradlew test`).
The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk` (a copy
is kept at `NutriTrack-debug.apk` in the project root).

## Requirements

- Android Studio Ladybug (2024.2.1) or newer
- JDK 17 (Android Studio's bundled JBR works)
- Android SDK Platform 35
- A device or emulator running Android 8.0 (API 26) or newer

## Run

1. Open the project root (`MobileApps/`) in Android Studio.
2. Let Gradle sync; accept any SDK component prompts.
3. Select the `app` configuration and run on a device or emulator.

The app needs network access for search only. Logged entries are stored locally.

## Install the debug APK

With a device connected over USB (or an emulator running):

```bash
./gradlew installDebug
# or
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Without a cable, copy `NutriTrack-debug.apk` to the phone (AirDrop, Drive, email)
and open it — you will need to allow "install unknown apps" for that source. The
APK is debug-signed, so it installs over USB/ADB or by sideloading, not from Play.

## Features

- **Today screen** — daily calorie summary, protein/carbs/fat progress, and the
  day's logged entries with delete actions.
- **Food search** — debounced Open Food Facts search, with per-100 g nutrition.
- **Portion logging** — pick a food, enter grams, see the scaled calories and
  macros, then add it to today's diary.
- **Local persistence** — Room database, reactive `Flow` queries, no account.
- **Material 3** — dynamic color on Android 12+, light/dark fallback palettes.
- **Architecture** — MVVM with unidirectional data flow, Hilt, StateFlow.

## Project structure

```text
app/src/main/java/com/example/nutritrack/
├── data/
│   ├── local/           Room entity, DAO, database
│   ├── remote/          Open Food Facts API, DTOs, mapper
│   └── repository/      FoodRepository + implementation
├── di/                  Hilt modules (database, network, repository)
├── domain/              Models, totals math
└── ui/
    ├── home/            Today screen, ViewModel, summary, entry rows
    ├── search/          Search screen, ViewModel, result row, log dialog
    ├── navigation/      Type-safe routes
    └── theme/           Material 3 theme, typography, spacing
```

## Data flow

`SearchViewModel` debounces the query, calls `FoodRepository.searchFoods`, and
maps Open Food Facts search hits to `FoodItem` domain objects. Logging a portion
scales the per-100 g values and inserts a `FoodEntryEntity`. `HomeViewModel`
observes Room for the current local date and derives `NutritionTotals`; the UI
collects the `StateFlow` with `collectAsStateWithLifecycle()`.

## Configuration notes

- **Package name** — `com.example.nutritrack` and the application ID are
  placeholders. Rename them before publishing to a store.
- **Goals** — `NutritionGoals` currently defaults to 2,000 kcal / 150 g protein /
  250 g carbs / 70 g fat. Make these editable and persist them (DataStore) next.
- **Open Food Facts** — search uses the free
  [Search-a-licious API](https://search.openfoodfacts.org/) at
  `search.openfoodfacts.org`; no key is required. The legacy `/cgi/search.pl`
  and `/api/v2/search` endpoints currently return an account wall, so the app
  does not use them. The app sends an identifying `User-Agent` as requested by
  Open Food Facts. Product data is available under the Open Database License
  (ODbL); attribute Open Food Facts if you ship this.
- **Date rollover** — `HomeViewModel` re-checks the local date every minute so
  the diary changes at midnight if the app stays open.
- **Images** — product images are intentionally not loaded, to keep the scaffold
  free of an image-loading dependency. Add Coil (with approval) if desired.
- **Local toolchain** — the build on this machine used a self-contained JDK 17
  and Android SDK 35 in `.local-toolchain/`, referenced by `local.properties`.
  Both are gitignored; Android Studio will use its own JDK and SDK instead.

## Tests

```bash
./gradlew test
```

Included unit tests cover nutrition totals, the Open Food Facts mapper, and the
search ViewModel (debounce, query length, and logging) using coroutines test and
Turbine with a fake repository. Good next additions: Room DAO tests and Compose UI
tests for the home and search screens.

## Next steps

1. Editable goals and onboarding (DataStore).
2. Meal grouping (breakfast/lunch/dinner/snacks) and day navigation.
3. Barcode scanning with ML Kit + Open Food Facts barcode lookup.
4. Entry editing and undo-delete.
5. Adaptive layout (NavigationRail/WindowSizeClass) for tablets and foldables.
