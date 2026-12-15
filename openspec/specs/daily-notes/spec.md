# daily-notes Specification

## Purpose

Lets the user record free-text context for a calendar day, such as a workout or a skipped meal, independently of the day's Food entries.

## Requirements

### Requirement: One note per calendar day

Each calendar day SHALL hold at most one Daily note. Saving a note for a day that already has one SHALL replace its text.

#### Scenario: Replace an existing note

- **WHEN** the user saves a new note for a day that already has one
- **THEN** the day's note shows the new text

#### Scenario: Notes survive an app restart

- **WHEN** the user saves a note and reopens the app
- **THEN** the saved note is still shown for that day

### Requirement: Notes are editable only for today

The Daily note SHALL be editable only for today. For any past day, the note SHALL be shown read-only when it exists.

#### Scenario: Past day with a note

- **WHEN** the user selects a past day that has a note
- **THEN** the summary shows the note text without an editable field

#### Scenario: Past day without a note

- **WHEN** the user selects a past day that has no note
- **THEN** the summary shows no note editor

#### Scenario: Today's note is editable

- **WHEN** the user selects today
- **THEN** the summary shows an editable note field and a Save action

### Requirement: Saving a note trims and normalizes text

Saving SHALL trim leading and trailing whitespace. Saving a note that is empty after trimming SHALL remove the day's note.

#### Scenario: Save trims whitespace

- **WHEN** the user saves text surrounded by whitespace
- **THEN** the stored and displayed note contains the trimmed text

#### Scenario: Saving an empty note removes it

- **WHEN** the user saves a note that is empty or only whitespace
- **THEN** the day no longer has a note

### Requirement: Notes are stored locally and work offline

Daily notes SHALL be stored on the device and SHALL remain available without a network connection.

#### Scenario: Saving and reading a note offline

- **WHEN** the device has no network connection and the user saves a note
- **THEN** the note is saved and appears the next time that day is selected

### Requirement: Note save failure keeps the draft

If saving a note fails, History SHALL show an error and SHALL keep the user's text in the field so it can be retried.

#### Scenario: Failed save

- **WHEN** saving a note fails
- **THEN** an error message appears and the entered text is not cleared

### Requirement: Notes do not appear in the chart

The calorie chart SHALL NOT show any marker for days that have a note.

#### Scenario: A day with a note in the chart

- **WHEN** a day has a note and is not the selected day
- **THEN** its chart slot looks the same as a day without a note
