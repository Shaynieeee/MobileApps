package com.example.nutritrack.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutritrack.R
import com.example.nutritrack.domain.model.DailyTotal
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryContent(
    uiState: HistoryUiState,
    onSelectDate: (LocalDate) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveNote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.history_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.md)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            if (uiState.hasHistoryError) {
                HistoryErrorCard()
            } else if (uiState.days.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                        CalorieBarChart(
                            days = uiState.days,
                            targetCalories = uiState.targetCalories,
                            selectedDate = uiState.selectedDate,
                            today = uiState.today,
                            onSelectDate = onSelectDate,
                        )
                        if (!uiState.hasAnyEntries) {
                            Text(
                                text = stringResource(R.string.history_empty_week),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                uiState.selectedDay?.let { selectedDay ->
                    DaySummaryCard(
                        day = selectedDay,
                        targetCalories = uiState.targetCalories,
                        isToday = uiState.isToday,
                        noteDraft = uiState.noteDraft,
                        savedNote = uiState.savedNote,
                        isSavingNote = uiState.isSavingNote,
                        hasNoteError = uiState.hasNoteError,
                        onNoteChange = onNoteChange,
                        onSaveNote = onSaveNote,
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryErrorCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Text(
            text = stringResource(R.string.history_error),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(Spacing.lg),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryContentPreview() {
    val today = LocalDate.of(2026, 12, 13)
    val days = (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        DailyTotal(
            date = date,
            calories = if (offset == 4) 0.0 else (offset + 2) * 280.0,
            protein = if (offset == 4) 0.0 else 110.0,
            carbs = if (offset == 4) 0.0 else 190.0,
            fat = if (offset == 4) 0.0 else 55.0,
            entryCount = if (offset == 4) 0 else 3,
        )
    }

    NutriTrackTheme {
        HistoryContent(
            uiState = HistoryUiState(
                days = days,
                selectedDate = today,
                today = today,
                noteDraft = "Felt good today.",
                savedNote = "Felt good today.",
            ),
            onSelectDate = {},
            onNoteChange = {},
            onSaveNote = {},
        )
    }
}
