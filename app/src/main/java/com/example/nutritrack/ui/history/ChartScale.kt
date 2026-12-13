package com.example.nutritrack.ui.history

import com.example.nutritrack.domain.model.DailyTotal

/**
 * Top of the chart's vertical scale in calories. It must contain both the
 * calorie target line and the tallest bar, with a little headroom above the
 * highest mark.
 */
internal fun chartMaxCalories(
    days: List<DailyTotal>,
    targetCalories: Int,
): Float {
    val tallestBar = days.maxOfOrNull { it.calories }?.toFloat() ?: 0f
    val highestMark = maxOf(tallestBar, targetCalories.toFloat())
    return if (highestMark <= 0f) 1f else highestMark * HEADROOM
}

private const val HEADROOM = 1.15f
