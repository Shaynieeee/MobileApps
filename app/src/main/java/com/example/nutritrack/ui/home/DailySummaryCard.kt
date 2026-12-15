package com.example.nutritrack.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritrack.R
import com.example.nutritrack.domain.model.NutritionTotals
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing
import kotlin.math.roundToInt

@Composable
fun DailySummaryCard(
    uiState: HomeUiState,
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
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Text(
                text = stringResource(R.string.home_intake_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(
                    R.string.home_calories_summary,
                    uiState.totals.calories.roundToInt(),
                    uiState.goals.calories,
                ),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = Spacing.xs),
            )
            Text(
                text = stringResource(R.string.home_remaining_calories, uiState.remainingCalories),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            LinearProgressIndicator(
                progress = { uiState.calorieProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.md)
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer,
            )

            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(
                text = stringResource(R.string.home_macros_title),
                style = MaterialTheme.typography.titleSmall,
            )

            val barColor = MaterialTheme.colorScheme.secondary
            val trackColor = MaterialTheme.colorScheme.secondaryContainer
            MacroProgressRow(
                label = stringResource(R.string.home_protein),
                consumed = uiState.totals.protein.roundToInt(),
                goal = uiState.goals.proteinGrams,
                progress = uiState.proteinProgress,
                modifier = Modifier.padding(top = Spacing.sm),
                barColor = barColor,
                trackColor = trackColor,
            )
            MacroProgressRow(
                label = stringResource(R.string.home_carbs),
                consumed = uiState.totals.carbs.roundToInt(),
                goal = uiState.goals.carbsGrams,
                progress = uiState.carbsProgress,
                modifier = Modifier.padding(top = Spacing.sm),
                barColor = barColor,
                trackColor = trackColor,
            )
            MacroProgressRow(
                label = stringResource(R.string.home_fat),
                consumed = uiState.totals.fat.roundToInt(),
                goal = uiState.goals.fatGrams,
                progress = uiState.fatProgress,
                modifier = Modifier.padding(top = Spacing.sm),
                barColor = barColor,
                trackColor = trackColor,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DailySummaryCardPreview() {
    NutriTrackTheme {
        DailySummaryCard(
            uiState = HomeUiState(
                totals = NutritionTotals(
                    calories = 1_250.0,
                    protein = 90.0,
                    carbs = 140.0,
                    fat = 42.0,
                ),
            ),
            modifier = Modifier.padding(Spacing.lg),
        )
    }
}
