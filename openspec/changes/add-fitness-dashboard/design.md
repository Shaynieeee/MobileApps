# Design

## Context

See `proposal.md` for motivation and `specs/` for required behavior.

The app is a single-module Android project using Jetpack Compose, Hilt, MVVM with `StateFlow`, Room, and type-safe Navigation. Room is at schema version 2 with `food_entries` and `daily_notes`. `HomeViewModel` observes today's food entries, while `HistoryViewModel` observes the last seven days. The theme currently uses Material 3 green colors with dynamic color and a dark palette, and screens use default Material shapes with flat cards.

## Goals / Non-Goals

**Goals:**

- Give Home a motivating fitness-dashboard layout with a compact weekly summary and circular burn tracker.
- Add local, offline activity logging that drives the summary and burn ring.
- Apply one cohesive light visual system (cream, coral, electric blue, rounded white cards with soft shadows) across Home, History, Search, dialogs, and navigation.
- Keep all existing food logging, History, and Search behavior working.
- Avoid new third-party dependencies.

**Non-Goals:**

- Health Connect, step sensors, heart-rate data, or automatic activity detection.
- Editable user profiles, configurable burn goals, or onboarding.
- Editing an activity after it is saved (delete and re-log instead).
- Dark mode or Material You dynamic color; the brief asks for a fixed light aesthetic.
- Changing daily-history or daily-notes behavior.

## Decisions

### Activity persistence in a dedicated Room table

Add `ActivityEntity` in table `activities` with `id`, `name`, `durationMinutes`, `caloriesBurned`, and `loggedAtEpochMillis`, indexed by `loggedAtEpochMillis`. Move the database to version 3 with `MIGRATION_2_3` creating the table and index, registered in `DatabaseModule`. The timestamp follows the existing `FoodRepositoryImpl` pattern: day windows are converted to epoch-millisecond bounds using the system timezone.

Activity queries mirror the food queries:

```sql
SELECT strftime('%Y-%m-%d', loggedAtEpochMillis / 1000, 'unixepoch', 'localtime') AS day,
       SUM(durationMinutes) AS minutes,
       SUM(caloriesBurned) AS caloriesBurned,
       COUNT(*) AS activityCount
FROM activities
WHERE loggedAtEpochMillis >= :startInclusive AND loggedAtEpochMillis < :endExclusive
GROUP BY day
ORDER BY day ASC
```

A pure domain function `fillMissingActivityDays` expands sparse rows to seven consecutive days so the weekly mini chart always has seven slots.

### Separate ActivityRepository

Add `ActivityRepository` with `observeActivities(date)`, `observeDailyActivityTotals(startDate, endDateExclusive)`, `addActivity(name, durationMinutes, caloriesBurned)`, and `deleteActivity(activity)`. Keeping it separate from `FoodRepository` avoids changing the existing repository contract and its test fakes. `HomeViewModel` injects both repositories and combines today's food entries, today's activities, and the seven-day totals into `HomeUiState`.

### Dashboard composition

Home remains a single scrollable `LazyColumn`, so existing food diary content and the new dashboard coexist without new navigation:

1. Header with a coral eyebrow label, bold title, and today's date.
2. `WeeklySummaryCard` at the top: compact white card with active days, active minutes, total calories burned, and a seven-bar sparkline of daily burned calories in electric blue.
3. `BurnGoalCard`: compact white card with a Canvas circular progress ring (electric blue progress on a pale blue track), today's burned kcal in the center, the goal, and a motivating remaining/goal-met line.
4. Today's activity section with a coral **Add activity** button and rows with delete actions.
5. The existing daily food summary, macros, today's log, and **Log food** FAB, restyled to match.

### Activity logging dialog and state

`AddActivityDialog` collects a name (with quick preset chips), duration in minutes, and calories burned using numeric fields. Confirm is disabled until name is non-blank and both numbers are positive. Saving state and error state live in `HomeViewModel`; success is emitted through a `HomeEvent.ActivityAdded` shared flow so the dialog closes, while failure keeps the dialog open and shows an inline error. The ViewModel rejects blank/invalid input defensively.

A fixed `ActivityGoals(dailyCaloriesBurned = 500)` supplies the daily burn target, matching how `NutritionGoals` is currently a constant default. Progress is capped at 1.0 for the ring while the numeric total can exceed the goal.

### Theme tokens and shape system

Replace the green palette with a fixed `lightColorScheme`:

- background and surface: warm cream `#FFF7EF`;
- card containers (`surfaceContainerLow/Highest`): white / near-white for rounded cards on cream;
- primary: coral `#FF6B5A` with soft coral container;
- secondary: electric blue `#2563EB` with pale blue container;
- ink text `#24201C`, muted `#7A7168`, warm outline `#E7DDD2`.

`MaterialTheme.shapes` uses 14–32 dp rounded corners so Cards, dialogs, buttons, and fields become rounded by default. Cards use 2 dp elevation for soft shadows. `NutriTrackTheme` ignores system dark mode and dynamic color. Window background and night resources are updated to cream so the launch window does not flash dark. Chart bars and the burn ring use `colorScheme.secondary`; primary actions, target line, and selected accents use `colorScheme.primary`.

## Risks / Trade-offs

- **Existing installs lose data on migration failure** → Ship `MIGRATION_2_3` without destructive fallback and smoke-test on an existing database/emulator.
- **Home screen becomes long** → Keep summary and burn cards compact and let the existing `LazyColumn` scroll; food diary stays below the fold.
- **Activity save feedback** → Use a shared event for dialog dismissal, matching `SearchViewModel`/`SearchScreen`, and show an inline error on failure without clearing inputs.
- **Midnight rollover of activity data** → `HomeViewModel` already re-checks the local date every minute; activities and the weekly window follow the same date flow so they roll over together.
- **Contrast of coral on white** → Use dark ink for body text and reserve coral for large text/actions/filled containers; electric blue is dark enough for labels.

## Migration Plan

1. Room version 3 adds `activities` with `MIGRATION_2_3`; existing food entries and daily notes are untouched.
2. App update keeps all existing diary data and starts with an empty activity log.
3. Rollback is a normal uninstall for this development build.
