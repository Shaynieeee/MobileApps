# Proposal

## Why

The app currently looks like a generic green Material diary and its Home screen only reports today's food intake. The user wants a motivating, modern fitness dashboard as the home screen, with a fresh cream/coral/electric-blue look applied consistently across the app. Because the app has no activity data yet, calories burned and the weekly activity summary need a new local activity log to be meaningful.

## What Changes

- Replace the green Material palette with a light fitness theme: soft cream background, white rounded cards with soft shadows, coral as the primary accent, electric blue for charts and emphasis, and clean sans-serif typography. Disable dynamic color and dark theme so the look stays consistent across screens.
- Turn Home into a **fitness dashboard**:
  - compact **weekly activity summary** at the top (active days, active minutes, calories burned, and a small seven-day bar chart);
  - compact **calories burned** card with a circular progress indicator against a daily burn goal;
  - today's activity list with add and delete actions;
  - today's food diary, macro progress, and food log stay available on the same screen.
- Add local **activity logging**: save an activity's name, duration in minutes, and calories burned to a new Room table, with a daily burn goal of 500 kcal. Activities are assigned to the current local day and can be deleted.
- Restyle History and Search with the same visual language without changing their behavior: electric-blue chart bars, coral target line and selection accents, white rounded cards, coral primary actions.
- Keep the existing daily-history and daily-notes requirements intact.

## Capabilities

### New Capabilities

- `activity-tracking`: local activity logging, per-day activity list, deletion, daily burn goal, and seven-day activity aggregation.
- `fitness-dashboard`: fitness dashboard home layout, weekly summary, circular burn progress, activity logging entry point, and preserved diary/search/history access.

### Modified Capabilities

- None.

## Impact

- **Data**: Room schema version 3 with an `activities` table and a `2 -> 3` migration; new `ActivityDao`.
- **Domain**: new `Activity`, `DailyActivityTotal`, and `ActivityGoals` models plus gap-filling for the weekly activity window.
- **Repository**: new `ActivityRepository` and `ActivityRepositoryImpl`; `FoodRepository` is unchanged.
- **UI**: new `ui/theme` tokens and shapes, redesigned Home dashboard with `WeeklySummaryCard`, `BurnGoalCard`, `ActivityRow`, and `AddActivityDialog`; restyled History, Search, dialogs, and bottom navigation.
- **Strings**: new English labels for the dashboard and activity logging.
- **Tests**: unit tests for activity gap filling, dashboard state math, and activity ViewModel behavior.
- **Dependencies**: none added.
