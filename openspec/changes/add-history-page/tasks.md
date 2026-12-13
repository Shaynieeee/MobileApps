# Tasks

## 1. Data layer

- [x] 1.1 Add `DailyNoteEntity`, `DailyNoteDao`, and the grouped daily-totals query to `FoodEntryDao`; move `NutriTrackDatabase` to version 2 with `MIGRATION_1_2` creating `daily_notes` and register the migration in `DatabaseModule`. Verify with `./gradlew :app:compileDebugKotlin`.
- [x] 1.2 Add the `DailyTotal` domain model and a pure gap-filling function that turns sparse daily rows into an ordered seven-day window. Verify with JUnit tests covering missing days, ordering, and entry counts.
- [x] 1.3 Extend `FoodRepository` and `FoodRepositoryImpl` with `observeDailyTotals(start, endExclusive)`, `observeDailyNote(date)`, and `saveDailyNote(date, text)`, deleting the row when the trimmed text is empty. Update test fakes and verify `./gradlew test` passes.

## 2. History state

- [x] 2.1 Implement `HistoryUiState` and `HistoryViewModel`: today selected by default, only selectable days change selection, note draft loaded per selected day, save trims and deletes empties, failed saves keep the draft and set an error. Verify with JUnit tests for default selection, past-day selection, today-only editing, and save/clear/error behavior.

## 3. Chart

- [x] 3.1 Extract the chart scale calculation (`max(target, largest total)` with headroom and a zero-safe floor) and verify with unit tests for a target-dominant week, a bar above target, and an all-zero week.
- [x] 3.2 Build `CalorieBarChart`: seven bar slots, dashed target line, weekday/date labels, per-day accessibility descriptions, grey disabled slots for empty past days, and today always selectable. Verify the Compose preview renders and `./gradlew :app:compileDebugKotlin` passes.

## 4. Screen and navigation

- [x] 4.1 Add English History strings to `app/src/main/res/values/strings.xml` (title, chart caption, target label, over/under target, note label, save, saved/error, empty-week message). Verify all string references compile.
- [x] 4.2 Build `HistoryContent` with the chart, `DaySummaryCard`, today's inline note editor with Save, read-only note for past days, and the load-error state. Verify with Compose previews and `./gradlew :app:compileDebugKotlin`.
- [x] 4.3 Add `HistoryRoute`, a root bottom navigation bar with Today and History in `NutriTrackApp`, keep the bar hidden on Search, and wire `HistoryScreen` with its ViewModel. Verify navigation by building and, when an emulator is available, switching between tabs and opening Search.

## 5. Integration verification

- [x] 5.1 Run `./gradlew test` and confirm every unit test passes, including the existing nutrition and search suites.
- [x] 5.2 Run `./gradlew assembleDebug` and confirm the debug APK is produced without new dependencies.
- [x] 5.3 Manual smoke test on an emulator or device: open History, select a past day, select today with and without entries, save a note, reopen the app, and confirm the note persists. Record the result; note the limitation if no device is available.
  - Result: passed on the `NutriTrack_API35` emulator. An empty past day refused selection, today stayed selected at 0 kcal, "SmokeNote" saved and survived a force-stop/relaunch, and the bottom bar was hidden on Search.

## Workflow follow-up

- Archive the change after review and verification, which merges the two new capabilities into `openspec/specs/`.
