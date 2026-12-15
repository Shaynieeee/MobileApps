# daily-history Specification

## Purpose

Gives the user a seven-day view of calorie intake so each day's total can be compared with the calorie target and with the other days at a glance.

## Requirements

### Requirement: History shows the last seven days

The History destination SHALL present the current local calendar day and the six preceding days, ordered oldest to newest, as one slot per day.

#### Scenario: Opening history shows seven day slots

- **WHEN** the user opens History
- **THEN** the chart contains seven day slots ending with today

#### Scenario: Days are ordered oldest to newest

- **WHEN** the chart is rendered
- **THEN** the leftmost slot is six days before today and the rightmost slot is today

### Requirement: Calorie chart with target line

History SHALL render one vertical bar per day whose height represents that day's total calories, and a horizontal dashed line at the calorie target. The vertical scale SHALL include both the largest daily total and the calorie target.

#### Scenario: Target line sits at the calorie goal

- **WHEN** no day exceeds the calorie target
- **THEN** the dashed line is drawn at the target and every bar ends below or at it

#### Scenario: A day exceeds the target

- **WHEN** a day's total calories exceed the calorie target
- **THEN** that bar extends above the target line and the chart scale grows to contain it

### Requirement: Days without food entries are disabled

A day with no Food entries SHALL render as a grey slot with no calorie bar and SHALL NOT be selectable, except that today SHALL always be selectable.

#### Scenario: Tapping an empty past day

- **WHEN** the user taps a past day that has no Food entries
- **THEN** the selected day does not change

#### Scenario: Today with no food entries

- **WHEN** today has no Food entries and the user taps today's slot
- **THEN** today becomes the selected day and its summary is shown

### Requirement: Selecting a day shows its summary

Tapping a selectable day SHALL select it and show a summary containing the date, total calories, Protein, Carbs, Fat, and the difference between the total and the calorie target.

#### Scenario: Day over the calorie target

- **WHEN** the selected day's total is above the calorie target
- **THEN** the summary states how many calories the day is over the target

#### Scenario: Day under the calorie target

- **WHEN** the selected day's total is below the calorie target
- **THEN** the summary states how many calories the day is under the target

#### Scenario: Macros are shown for the selected day

- **WHEN** a day with Food entries is selected
- **THEN** the summary shows the day's total Protein, Carbs, and Fat in grams

### Requirement: Today is selected by default

When History opens, today SHALL be the selected day and its summary SHALL be visible.

#### Scenario: First open selects today

- **WHEN** the user opens History
- **THEN** today's slot is marked as selected and today's summary is shown below the chart

### Requirement: History is reachable from bottom navigation

The app SHALL provide bottom navigation with Today and History destinations. Opening History SHALL NOT require leaving the Today diary.

#### Scenario: Switching between Today and History

- **WHEN** the user taps History in the bottom navigation
- **THEN** the History screen replaces Today and History is marked selected

#### Scenario: Returning to Today

- **WHEN** the user taps Today in the bottom navigation from History
- **THEN** the Today diary is shown again

### Requirement: History load failure is visible

If daily totals cannot be read, History SHALL show an error message instead of an empty chart.

#### Scenario: Totals fail to load

- **WHEN** reading daily totals fails
- **THEN** History shows an error message and does not present the failure as zero-calorie days
