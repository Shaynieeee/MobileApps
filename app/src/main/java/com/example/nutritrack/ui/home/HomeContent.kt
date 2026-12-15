package com.example.nutritrack.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutritrack.R
import com.example.nutritrack.domain.model.Activity
import com.example.nutritrack.domain.model.DailyActivityTotal
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.model.NutritionTotals
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing
import java.time.LocalDate

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onAddFood: () -> Unit,
    onDeleteEntry: (FoodEntry) -> Unit,
    onAddActivity: () -> Unit,
    onDeleteActivity: (Activity) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddFood,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = MaterialTheme.shapes.large,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.home_add_food)) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = Spacing.lg,
                end = Spacing.lg,
                top = Spacing.lg,
                bottom = Spacing.fabClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item(key = "header", contentType = "header") {
                DashboardHeader(dateLabel = uiState.dateLabel)
            }

            if (uiState.hasError) {
                item(key = "error", contentType = "error") {
                    DashboardErrorCard()
                }
            } else {
                item(key = "weekly", contentType = "weekly") {
                    WeeklySummaryCard(
                        activeDays = uiState.weeklyActiveDays,
                        activeMinutes = uiState.weeklyMinutes,
                        caloriesBurned = uiState.weeklyBurned,
                        days = uiState.weekDays,
                    )
                }

                item(key = "burn", contentType = "burn") {
                    BurnGoalCard(
                        burnedToday = uiState.burnedToday,
                        goal = uiState.burnGoal,
                        progress = uiState.burnProgress,
                        goalMet = uiState.burnGoalMet,
                        remaining = uiState.burnedRemaining,
                    )
                }

                item(key = "activity-title", contentType = "header") {
                    ActivitySectionHeader(onAddActivity = onAddActivity)
                }

                if (uiState.activities.isEmpty()) {
                    item(key = "activity-empty", contentType = "empty") {
                        EmptyActivityCard()
                    }
                } else {
                    items(
                        items = uiState.activities,
                        key = { "activity-${it.id}" },
                        contentType = { "activity" },
                    ) { activity ->
                        ActivityRow(
                            activity = activity,
                            onDelete = { onDeleteActivity(activity) },
                        )
                    }
                }
            }

            item(key = "summary", contentType = "summary") {
                DailySummaryCard(uiState = uiState)
            }

            item(key = "log-title", contentType = "header") {
                Text(
                    text = stringResource(R.string.home_todays_log),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(top = Spacing.sm)
                        .semantics { heading() },
                )
            }

            if (uiState.entries.isEmpty() && !uiState.hasError) {
                item(key = "empty", contentType = "empty") {
                    EmptyLog()
                }
            } else {
                items(
                    items = uiState.entries,
                    key = { it.id },
                    contentType = { "entry" },
                ) { entry ->
                    FoodEntryRow(
                        entry = entry,
                        onDelete = { onDeleteEntry(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader(dateLabel: String) {
    Column(modifier = Modifier.padding(bottom = Spacing.xs)) {
        Text(
            text = stringResource(R.string.home_kicker),
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.home_dashboard_title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier
                .padding(top = Spacing.xs)
                .semantics { heading() },
        )
        if (dateLabel.isNotEmpty()) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}

@Composable
private fun ActivitySectionHeader(onAddActivity: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.dashboard_activity_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Button(
            onClick = onAddActivity,
            shape = CircleShape,
            contentPadding = PaddingValues(
                horizontal = Spacing.md,
                vertical = Spacing.xs,
            ),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(Spacing.xs))
            Text(
                text = stringResource(R.string.dashboard_add_activity),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun DashboardErrorCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Text(
            text = stringResource(R.string.home_dashboard_load_error),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(Spacing.lg),
        )
    }
}

@Composable
private fun EmptyActivityCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
        ) {
            Text(
                text = stringResource(R.string.dashboard_activity_empty_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.dashboard_activity_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}

@Composable
private fun EmptyLog() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.home_empty_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.home_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.sm),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    val today = LocalDate.of(2026, 12, 15)
    val weekDays = (6 downTo 0).map { offset ->
        DailyActivityTotal(
            date = today.minusDays(offset.toLong()),
            minutes = if (offset % 2 == 0) 35 else 0,
            caloriesBurned = if (offset % 2 == 0) 300 else 0,
            activityCount = if (offset % 2 == 0) 1 else 0,
        )
    }
    NutriTrackTheme {
        HomeContent(
            uiState = HomeUiState(
                dateLabel = "Tuesday, December 15",
                entries = listOf(
                    FoodEntry(
                        id = 1,
                        name = "Greek yogurt",
                        brand = "Acme",
                        grams = 170.0,
                        calories = 100.0,
                        protein = 17.0,
                        carbs = 6.0,
                        fat = 0.5,
                        loggedAtEpochMillis = 0L,
                    ),
                    FoodEntry(
                        id = 2,
                        name = "Banana",
                        brand = null,
                        grams = 120.0,
                        calories = 107.0,
                        protein = 1.3,
                        carbs = 27.4,
                        fat = 0.4,
                        loggedAtEpochMillis = 0L,
                    ),
                ),
                totals = NutritionTotals(
                    calories = 207.0,
                    protein = 18.3,
                    carbs = 33.4,
                    fat = 0.9,
                ),
                activities = listOf(
                    Activity(
                        id = 1,
                        name = "Running",
                        durationMinutes = 30,
                        caloriesBurned = 320,
                        loggedAtEpochMillis = 0L,
                    ),
                ),
                weekDays = weekDays,
            ),
            onAddFood = {},
            onDeleteEntry = {},
            onAddActivity = {},
            onDeleteActivity = {},
        )
    }
}
