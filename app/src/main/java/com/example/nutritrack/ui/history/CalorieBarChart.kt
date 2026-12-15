package com.example.nutritrack.ui.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritrack.R
import com.example.nutritrack.domain.model.DailyTotal
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Seven daily calorie bars with a dashed calorie target line.
 *
 * Each day is its own clickable node so screen readers can announce the date
 * and calories; an empty past day is greyed out and not clickable.
 */
@Composable
fun CalorieBarChart(
    days: List<DailyTotal>,
    targetCalories: Int,
    selectedDate: LocalDate,
    today: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (days.isEmpty()) return

    val locale = Locale.getDefault()
    val shortDayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE", locale) }
    val fullDayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEEE, MMM d", locale) }
    val scaleMax = chartMaxCalories(days, targetCalories)
    val barColor = MaterialTheme.colorScheme.secondary
    val mutedBarColor = barColor.copy(alpha = 0.32f)
    val disabledColor = MaterialTheme.colorScheme.surfaceVariant
    val targetColor = MaterialTheme.colorScheme.primary
    val selectedColor = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(12.dp)

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.history_chart_caption, targetCalories),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.md))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(CHART_HEIGHT),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val targetFraction = (targetCalories / scaleMax).coerceIn(0f, 1f)
                val targetY = size.height * (1f - targetFraction)
                drawLine(
                    color = targetColor,
                    start = Offset(0f, targetY),
                    end = Offset(size.width, targetY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(BAR_GAP),
            ) {
                days.forEach { day ->
                    val isToday = day.date == today
                    val enabled = day.hasEntries || isToday
                    val isSelected = day.date == selectedDate
                    val fraction = (day.calories / scaleMax).toFloat().coerceIn(0f, 1f)
                    val dayLabel = day.date.format(fullDayFormatter)
                    val description = if (day.hasEntries) {
                        stringResource(
                            R.string.history_day_description,
                            dayLabel,
                            day.calories.roundToInt(),
                        )
                    } else {
                        stringResource(R.string.history_day_empty_description, dayLabel)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(shape)
                            .background(if (enabled) Color.Transparent else disabledColor)
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, selectedColor, shape)
                                } else {
                                    Modifier
                                },
                            )
                            .semantics {
                                contentDescription = description
                                selected = isSelected
                            }
                            .clickable(enabled = enabled) { onSelectDate(day.date) },
                    ) {
                        if (enabled && day.hasEntries && fraction > 0f) {
                            Canvas(Modifier.fillMaxSize()) {
                                val barHeight = size.height * fraction
                                val inset = size.width * 0.18f
                                drawRoundRect(
                                    color = if (isSelected) barColor else mutedBarColor,
                                    topLeft = Offset(inset, size.height - barHeight),
                                    size = Size(size.width - inset * 2, barHeight),
                                    cornerRadius = CornerRadius(6.dp.toPx()),
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BAR_GAP),
        ) {
            days.forEach { day ->
                Text(
                    text = day.date.format(shortDayFormatter),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (day.date == selectedDate) {
                        selectedColor
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalorieBarChartPreview() {
    val today = LocalDate.of(2026, 12, 13)
    val days = (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        DailyTotal(
            date = date,
            calories = offset * 250.0,
            entryCount = if (offset == 3) 0 else 2,
        )
    }

    NutriTrackTheme {
        CalorieBarChart(
            days = days,
            targetCalories = 2_000,
            selectedDate = today,
            today = today,
            onSelectDate = {},
        )
    }
}

private val CHART_HEIGHT = 180.dp
private val BAR_GAP = 6.dp
