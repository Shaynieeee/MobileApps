# Tasks

## 1. Activity data layer

- [x] 1.1 Add `ActivityEntity`, `ActivityDao`, and `DailyActivityRow`; move `NutriTrackDatabase` to version 3 with `MIGRATION_2_3` creating `activities` and its index, register it in `DatabaseModule`, and provide `ActivityDao`. Verify with `./gradlew :app:compileDebugKotlin`.
- [x] 1.2 Add `Activity`, `DailyActivityTotal`, and `ActivityGoals` domain models plus `fillMissingActivityDays` in the domain layer. Verify with JUnit tests for empty weeks, ordering, and aggregation.
- [x] 1.3 Add `ActivityRepository` and `ActivityRepositoryImpl` for observing today's activities, observing seven-day daily totals, adding an activity, and deleting an activity; bind it in `RepositoryModule`. Verify compilation.

## 2. Dashboard state

- [x] 2.1 Extend `HomeUiState` with activities, weekly totals, burn goal, derived burned total, remaining/over-goal labels, burn progress, weekly active days/minutes/kcal, and max daily burn for the mini chart.
- [x] 2.2 Update `HomeViewModel` to combine today's food entries, today's activities, and the seven-day activity totals; add `addActivity`, `deleteActivity`, save/error state, and a `HomeEvent.ActivityAdded` event. Verify with JUnit tests and existing suites.

## 3. Visual theme

- [x] 3.1 Replace theme colors with the cream/coral/electric-blue palette, add rounded shapes, update typography, disable dynamic color/dark mode, and update window background/night resources. Verify previews compile.
- [x] 3.2 Restyle bottom navigation, History, Search, food entry rows, macro rows, and dialogs using the new palette and rounded elevated cards; make History chart bars electric blue with a coral target line and selection accents.

## 4. Fitness dashboard UI

- [x] 4.1 Add `WeeklySummaryCard` and `BurnGoalCard` (Canvas circular progress ring) components and English strings. Verify previews compile.
- [x] 4.2 Build `AddActivityDialog` with preset chips, validation, saving state, and inline error; add `ActivityRow` list items with delete actions.
- [x] 4.3 Recompose `HomeContent` as a fitness dashboard: header, weekly summary at top, burn ring card, today's activities, then the existing food summary, macros, log, and FAB. Wire `HomeScreen` to the ViewModel event and dialog state.

## 5. Integration verification

- [x] 5.1 Run `./gradlew test` and confirm every unit test passes, including new activity/dashboard tests.
- [x] 5.2 Run `./gradlew assembleDebug` and confirm the debug APK builds.
- [x] 5.3 Smoke test on an emulator: open the dashboard, log an activity, verify ring and weekly summary update, delete the activity, switch to History and Search, log food, and confirm existing data persists.
  - Result: passed on the `NutriTrack_API35` emulator. The cream/coral/electric-blue dashboard rendered with the weekly summary first and the burn ring below it. Logging "Running" (30 min, 320 kcal) updated Active days to 1, Active min to 30, kcal burned to 320, and the ring to 320 / 500 kcal with "180 kcal to go"; the activity survived a force-stop/relaunch and deleting it returned the dashboard to zero. History showed the restyled electric-blue chart, coral target line, and Today summary; Search opened, found "Banana", and logging 100 g updated Today's intake to 89 kcal on Home.
