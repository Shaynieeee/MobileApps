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
import androidx.compose.ui.tooling.preview.Preview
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(Spacing.xl)) {
            Text(
                text = stringResource(R.string.macro_calories),
                style = MaterialTheme.typography.labelLarge,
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
            )
            LinearProgressIndicator(
                progress = { uiState.calorieProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.md)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(
                text = stringResource(R.string.home_macros_title),
                style = MaterialTheme.typography.titleSmall,
            )

            val barColor = MaterialTheme.colorScheme.onPrimaryContainer
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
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
