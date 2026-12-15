# Spec Delta

## Purpose

Lets the user record workouts and other activities locally so the app can track calories burned and summarize weekly activity without a network connection.

## ADDED Requirements

### Requirement: User can log an activity for today

The app SHALL let the user save an activity with a non-blank name, a positive duration in minutes, and a positive number of calories burned. The activity SHALL belong to the current local calendar day.

#### Scenario: Saving a valid activity

- **WHEN** the user enters "Running", 30 minutes, and 320 kcal and confirms
- **THEN** the activity appears in today's activity list

#### Scenario: Invalid activity input is rejected

- **WHEN** the activity name is blank, the duration is zero, or the calories burned is zero
- **THEN** the confirm action is unavailable and nothing is saved

### Requirement: Activities can be deleted

Today's activity list SHALL show each activity's name, duration, and calories burned, and SHALL let the user delete an activity.

#### Scenario: Deleting an activity

- **WHEN** the user deletes an activity from today's list
- **THEN** the activity is removed and today's burned total decreases by its calories

### Requirement: Activities are stored locally and work offline

Activities SHALL be stored on the device and SHALL remain available without a network connection.

#### Scenario: Activities survive an app restart

- **WHEN** the user logs an activity and reopens the app
- **THEN** the activity is still shown for that day

### Requirement: Daily burn total and goal

The app SHALL compare today's total calories burned from logged activities against a daily burn goal of 500 kcal. The progress indicator SHALL cap at 100% while the numeric total may exceed the goal.

#### Scenario: Below the daily burn goal

- **WHEN** today's logged activities total 200 kcal
- **THEN** the tracker shows 200 of 500 kcal and progress of 40%

#### Scenario: Above the daily burn goal

- **WHEN** today's logged activities total 700 kcal
- **THEN** the tracker shows 700 kcal, progress is full, and no remaining amount is shown

### Requirement: Weekly activity summary

The app SHALL summarize the current local day and the six preceding days as active days, total active minutes, total calories burned, and a per-day calorie-burn series. The summary SHALL update when activities are added or deleted.

#### Scenario: Empty week

- **WHEN** there are no activities in the last seven days
- **THEN** the weekly summary shows zero active days, zero active minutes, and zero calories burned

#### Scenario: Week with activities

- **WHEN** activities exist on two of the last seven days totaling 90 minutes and 650 kcal
- **THEN** the weekly summary shows 2 active days, 90 active minutes, and 650 kcal burned

### Requirement: Activity save failure keeps the draft

If saving an activity fails, the app SHALL show an error and SHALL keep the entered values so the user can retry.

#### Scenario: Failed save

- **WHEN** saving an activity fails
- **THEN** an error message appears and the entered name, duration, and calories stay in the form

### Requirement: Activity load failure is visible

If today's activities or the weekly activity totals cannot be read, the dashboard SHALL show an error message instead of presenting the failure as zero activity.

#### Scenario: Activity data fails to load

- **WHEN** reading activity data fails
- **THEN** the dashboard shows an error message
