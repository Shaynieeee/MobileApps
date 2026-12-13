package com.example.nutritrack.ui.history

import androidx.compose.runtime.Immutable
import com.example.nutritrack.domain.model.DailyTotal
import com.example.nutritrack.domain.model.NutritionGoals
import java.time.LocalDate
import kotlin.math.roundToInt

@Immutable
data class HistoryUiState(
    val days: List<DailyTotal> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val noteDraft: String = "",
    val savedNote: String? = null,
    val isSavingNote: Boolean = false,
    val hasHistoryError: Boolean = false,
    val hasNoteError: Boolean = false,
    val targetCalories: Int = NutritionGoals().calories,
) {
    val selectedDay: DailyTotal?
        get() = days.firstOrNull { it.date == selectedDate }

    val isToday: Boolean
        get() = selectedDate == today

    val selectedCalories: Int
        get() = (selectedDay?.calories ?: 0.0).roundToInt()

    /** Positive when the selected day is over the calorie target. */
    val caloriesOverTarget: Int
        get() = selectedCalories - targetCalories

    val hasAnyEntries: Boolean
        get() = days.any { it.hasEntries }
}
