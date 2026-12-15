package com.example.nutritrack.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritrack.R
import com.example.nutritrack.domain.model.DailyActivityTotal
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing
import java.time.LocalDate

/**
 * Compact weekly activity summary shown at the top of the fitness dashboard:
 * three headline numbers and a small electric-blue seven-day bar sparkline.
 */
@Composable
fun WeeklySummaryCard(
    activeDays: Int,
    activeMinutes: Int,
    caloriesBurned: Int,
    days: List<DailyActivityTotal>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.dashboard_weekly_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.dashboard_weekly_caption),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                WeeklyStat(
                    value = activeDays.toString(),
                    label = stringResource(R.string.dashboard_weekly_active_days),
                    modifier = Modifier.weight(1f),
                )
                WeeklyStat(
                    value = activeMinutes.toString(),
                    label = stringResource(R.string.dashboard_weekly_minutes),
                    modifier = Modifier.weight(1f),
                )
                WeeklyStat(
                    value = caloriesBurned.toString(),
                    label = stringResource(R.string.dashboard_weekly_burned),
                    modifier = Modifier.weight(1f),
                    valueColor = MaterialTheme.colorScheme.secondary,
                )
            }

            if (days.isNotEmpty()) {
                val maxBurned = (days.maxOfOrNull { it.caloriesBurned } ?: 0).coerceAtLeast(1)
                val chartDescription = stringResource(R.string.dashboard_weekly_chart_description)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(SPARKLINE_HEIGHT)
                        .semantics { contentDescription = chartDescription },
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    days.forEach { day ->
                        val hasActivity = day.caloriesBurned > 0
                        val fraction = if (hasActivity) {
                            (day.caloriesBurned.toFloat() / maxBurned).coerceIn(0.14f, 1f)
                        } else {
                            0.08f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.58f)
                                    .fillMaxHeight(fraction)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(
                                        if (hasActivity) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        },
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WeeklySummaryCardPreview() {
    val today = LocalDate.of(2026, 12, 15)
    val days = (6 downTo 0).map { offset ->
        DailyActivityTotal(
            date = today.minusDays(offset.toLong()),
            minutes = if (offset % 2 == 0) 30 else 0,
            caloriesBurned = if (offset % 2 == 0) 280 else 0,
            activityCount = if (offset % 2 == 0) 1 else 0,
        )
    }
    NutriTrackTheme {
        WeeklySummaryCard(
            activeDays = 4,
            activeMinutes = 120,
            caloriesBurned = 1_120,
            days = days,
            modifier = Modifier.padding(Spacing.lg),
        )
    }
}

private val SPARKLINE_HEIGHT = 42.dp
