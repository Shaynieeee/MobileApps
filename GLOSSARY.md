# NutriTrack

An offline-first calorie and macro tracker. It records food portions in a local diary and compares each day's intake against fixed nutrition targets.

## Language

**Food entry**: One food portion logged at a specific time, with grams, calories, and macros.
_Avoid_: log item, record, meal

**Diary**: The set of **Food entries** logged on one local calendar day.
_Avoid_: journal, log history

**Daily note**: Free-text note attached to one calendar day, independent of that day's **Food entries**.
_Avoid_: comment, memo, journal entry

**History**: The read-only view of the last seven calendar days, showing each day's calorie total.
_Avoid_: report, stats, analytics

**Calorie target**: The daily calorie goal that a day's total is compared against.
_Avoid_: budget, limit, quota

**Selected day**: The calendar day whose summary and **Daily note** are currently shown on **History**.
_Avoid_: active day, current day

**Macros**: Protein, carbs, and fat, tracked alongside calories.
_Avoid_: nutrients, macros breakdown
