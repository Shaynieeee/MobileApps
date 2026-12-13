package com.example.nutritrack.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.nutritrack.R
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.model.NutritionTotals
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onAddFood: () -> Unit,
    onDeleteEntry: (FoodEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.home_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddFood,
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
                top = Spacing.md,
                bottom = Spacing.fabClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (uiState.dateLabel.isNotEmpty()) {
                item(key = "date", contentType = "header") {
                    Text(
                        text = uiState.dateLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "summary", contentType = "summary") {
                DailySummaryCard(uiState = uiState)
            }

            if (uiState.hasError) {
                item(key = "error", contentType = "error") {
                    LoadErrorBanner()
                }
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
private fun LoadErrorBanner() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Text(
            text = stringResource(R.string.home_load_error),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(Spacing.lg),
        )
    }
}

@Composable
private fun EmptyLog() {
    Card(modifier = Modifier.fillMaxWidth()) {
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
    NutriTrackTheme {
        HomeContent(
            uiState = HomeUiState(
                dateLabel = "Wednesday, December 10",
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
            ),
            onAddFood = {},
            onDeleteEntry = {},
        )
    }
}
