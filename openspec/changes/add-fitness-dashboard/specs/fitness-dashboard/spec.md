# Spec Delta

## Purpose

Defines the fitness dashboard home screen and the shared light visual system that makes the app feel motivating, fresh, and energetic while keeping existing tracking features reachable.

## ADDED Requirements

### Requirement: Weekly activity summary is shown at the top of Home

When Home opens, the compact weekly activity summary SHALL appear at the top of the screen before the burn tracker and the food diary content.

#### Scenario: Opening the dashboard

- **WHEN** the user opens the Home tab
- **THEN** the weekly activity summary is the first content card shown, followed by the calories-burned tracker

### Requirement: Calories-burned tracker uses a circular progress indicator

The dashboard SHALL show today's calories burned in a compact card with a circular progress indicator against the daily burn goal, along with the numeric burned amount and goal.

#### Scenario: Ring reflects today's burn progress

- **WHEN** today's activities total 250 kcal against a 500 kcal goal
- **THEN** the circular indicator is half filled and the card shows 250 and 500 kcal

### Requirement: Activities can be logged from the dashboard

The dashboard SHALL provide an add-activity action that opens a form for name, duration, and calories burned, and SHALL list today's activities with delete actions.

#### Scenario: Empty activity list

- **WHEN** today has no activities
- **THEN** the dashboard shows an empty-activity message and the add-activity action

#### Scenario: Add action opens the activity form

- **WHEN** the user taps the add-activity action
- **THEN** the activity form opens with name, duration, and calories burned fields

### Requirement: Food diary and other screens remain available

The fitness dashboard SHALL keep today's food summary, macros, food entries, and the log-food action on Home. History and food search SHALL remain reachable and functional.

#### Scenario: Logging food from the dashboard

- **WHEN** the user taps the log-food action on Home
- **THEN** the food search screen opens

#### Scenario: Opening History from the dashboard

- **WHEN** the user taps History in the bottom navigation
- **THEN** the seven-day History screen opens with its chart and notes

### Requirement: Visual system uses a light cream fitness theme

The app SHALL use a light cream background, white rounded cards with soft shadows, coral as the primary accent, electric blue for charts and emphasis, and clean sans-serif typography across Home, History, Search, dialogs, and navigation.

#### Scenario: Screens share the light theme

- **WHEN** any app screen is displayed, including when the system is in dark mode
- **THEN** the screen uses the cream background, white rounded cards, coral primary accents, and electric-blue chart or emphasis elements
