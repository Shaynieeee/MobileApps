# Design

## Context

See `proposal.md` for motivation and `specs/` for required behavior.

The app is a single-module Android project: Compose UI, Hilt, MVVM with `StateFlow`, Room for local data, and a repository that exposes `Flow`s. Room is at schema version 1 with one table, `food_entries`; entries carry `loggedAtEpochMillis`, and existing queries map a local-day window to epoch milliseconds. There is no chart library and no persisted nutrition goals (`NutritionGoals` is a constant default). Navigation is a type-safe `NavHost` with Home and Search destinations.

## Goals / Non-Goals

**Goals:**

- Add a seven-day calorie history with a target line and a per-day summary.
- Persist one free-text daily note per day, editable only for today.
- Keep the app free of new dependencies and keep data local.
- Keep date and timezone handling consistent with the existing diary.

**Non-Goals:**

- Editing notes for past days, or note reminders/notifications.
- Note markers inside the chart (the summary card is the only place a note appears).
- Configurable ranges (30/90 days), chart libraries, or goal editing.
- A per-day list of food entries on History; that stays on Today.
- Live rollover at midnight while History is open; the window is computed when History loads.

## Decisions

### Notes in a dedicated Room table

Add `DailyNoteEntity` with an ISO-8601 local date (`yyyy-MM-dd`) as the primary key and the note text. A dedicated table keeps notes queryable and reactive through the existing Room flow, unlike a DataStore blob that would need manual map merging and would not share queries with food data. Saving an empty note deletes the row, so "no note" has one representation.

The database moves to version 2 with a `MIGRATION_1_2` that creates `daily_notes`. No destructive fallback: existing diaries must survive the upgrade.

### Aggregate daily totals in SQL, fill gaps in the domain

`FoodEntryDao` gains a grouped query over the seven-day window:

```sql
SELECT strftime('%Y-%m-%d', loggedAtEpochMillis / 1000, 'unixepoch', 'localtime') AS day,
       SUM(calories) AS calories,
       SUM(protein)  AS protein,
       SUM(carbs)    AS carbs,
       SUM(fat)      AS fat,
       COUNT(*)      AS entryCount
FROM food_entries
WHERE loggedAtEpochMillis >= :startInclusive AND loggedAtEpochMillis < :endExclusive
GROUP BY day
ORDER BY day
```

SQLite `localtime` matches the device timezone used by `FoodRepositoryImpl` when it computes day boundaries. The query returns only days with entries; a pure domain function fills the seven-day window with zero-total days so the chart always has seven slots and can distinguish "no entries" (`entryCount == 0`) from a genuine zero-calorie day.

Alternative considered: reuse `observeEntriesBetween` and group in Kotlin. Simpler, but it loads every entry and repeats the work on each collection; the grouped query keeps the UI cost flat as the diary grows.

### Draft and saved note in the ViewModel

`HistoryViewModel` owns `selectedDate`, `noteDraft`, and `isSaving`. It observes the saved note for the selected day and copies it into the draft when the selected date changes; while the user types, no Room emission occurs, so the draft is stable. After a successful save, Room emits the stored text, which matches the draft. This keeps save semantics testable without putting business logic in the composable.

The today-only rule is evaluated with `LocalDate.now()` in the ViewModel, not in the UI, so the rule is one testable check. A failed save sets an error flag and leaves the draft untouched.

### Chart drawn with Compose Canvas, one composable per bar

The chart is a fixed-height `Box` containing:

- a full-width `Canvas` that draws the baseline and the dashed target line, and
- a `Row` of seven equal-width day slots, each a clickable `Canvas` that draws its own bar.

Per-bar composables keep each day individually clickable and give it its own semantics (`contentDescription` with the date and calories), which a single pointer-mapped canvas would not. The vertical scale is `max(target, largestDailyTotal) * 1.15`, with a floor to avoid division by zero.

Alternatives considered: Vico (adds a dependency and APK size for one chart) and Material 3 `LinearProgressIndicator` rows (cannot express bars + target line cleanly).

### Bottom navigation at the app root

`NutriTrackApp` wraps the `NavHost` in a root `Scaffold` whose `bottomBar` is a `NavigationBar` with Today and History. The bar is hidden when the current route is Search, which remains a full-screen push opened from the Today FAB. Each destination keeps its own top app bar and FAB. Selecting a bottom item uses `navigate` with `popUpTo` the start destination and `launchSingleTop` so the back stack does not grow.

### Selected day summary

The summary card receives `selectedDay: DailyTotal`, the target, and today's note state. It renders the date, calories, macros, and an "over/under target" line. The editor is shown only when the selected day is today; otherwise an existing note is read-only text. This keeps `HistoryContent` stateless apart from the note field, which is hoisted to the ViewModel.

## Risks / Trade-offs

- **Timezone drift between SQL and Kotlin** → The DAO uses `localtime` and the repository uses the system zone for boundaries. Keep both in one place, and unit-test gap filling with fixed dates; an instrumentation test for the SQL would be the follow-up if DST edge cases appear.
- **Migration bugs break existing diaries** → Add `MIGRATION_1_2` and verify the app opens on an existing database; no destructive fallback.
- **Canvas chart accessibility** → Each day slot is a separate clickable node with a spoken date/calories description; add a text alternative in the summary card for the selected day.
- **Nested `Scaffold` padding overlaps the bottom bar** → The root scaffold applies inner padding to the `NavHost`; destination screens keep their own insets and FAB placement.
- **Midnight while History is open** → The seven-day window is fixed at load. Reopening History recomputes it, which is acceptable for this version and documented as a non-goal.
- **Note draft overwritten by a late Room emission** → Reset the draft only when the selected date changes; saved text is identical to the draft after a successful save.

## Migration Plan

1. Ship schema version 2 with `MIGRATION_1_2`; existing installs keep their food entries and gain an empty `daily_notes` table.
2. Rollback is a normal uninstall for this development build; no server-side data exists.
3. If the migration proves unsafe, a follow-up change can export notes before altering the schema; no rollback path is needed for the seven-day chart itself.
