# Proposal

## Why

The diary only shows today, so a user cannot see whether their intake is trending toward or away from their calorie target, and there is nowhere to record the context that explains a day's number. A seven-day history with a calorie target line and a short daily note turns isolated daily totals into a trend the user can act on.

## What Changes

- Add a **History** destination to a bottom navigation bar (`Today` | `History`). Search stays a pushed destination opened from the Today FAB.
- Show a seven-day bar chart of **daily calorie totals**, with a dashed **calorie target** line at the configured goal.
- Days with no **Food entries** render as disabled grey slots. Today is always selectable, even at 0 kcal.
- Tapping a day selects it and shows a summary card: date, total calories, **Macros**, and the difference from the calorie target.
- Add a **Daily note**: free text stored locally, editable only for today through an inline field with a Save button. Past days show their note read-only; no note marker appears in the chart.
- Persist notes in a new Room table `daily_notes`, keyed by calendar date.
- Draw the chart with Compose Canvas; no new third-party dependency.

## Capabilities

### New Capabilities

- `daily-history`: seven-day calorie history, chart rendering, target comparison, day selection, and the day summary.
- `daily-notes`: per-day free-text note with save semantics and today-only editing.

### Modified Capabilities

- None.

## Impact

- **Data**: Room schema version 2 with a `daily_notes` table and a `1 -> 2` migration; new DAO queries for aggregated daily totals and note reads/writes.
- **Domain**: new `DailyTotal` model and gap-filling for days without entries.
- **Repository**: `FoodRepository` gains history and note operations.
- **UI**: new `ui/history` package, a bottom navigation bar in `NutriTrackApp`, new strings, and a custom Compose Canvas chart.
- **Tests**: unit tests for daily-total gap filling, chart scaling, and the history ViewModel.
- **Dependencies**: none added.
