package com.example.nutritrack.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
 * Summary of the Selected day. The Daily note editor is only offered for
 * today; past days show their note read-only.
 */
@Composable
fun DaySummaryCard(
    day: DailyTotal,
    targetCalories: Int,
    isToday: Boolean,
    noteDraft: String,
    savedNote: String?,
    isSavingNote: Boolean,
    hasNoteError: Boolean,
    onNoteChange: (String) -> Unit,
    onSaveNote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = Locale.getDefault()
    val todayFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val dayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEEE, MMM d", locale) }
    val dateLabel = if (isToday) {
        stringResource(R.string.history_today_prefix, day.date.format(todayFormatter))
    } else {
        day.date.format(dayFormatter)
    }
    val overTarget = day.calories.roundToInt() - targetCalories
    val deltaLabel = when {
        overTarget > 0 -> stringResource(R.string.history_over_target, overTarget)
        overTarget < 0 -> stringResource(R.string.history_under_target, -overTarget)
        else -> stringResource(R.string.history_on_target)
    }
    val hasChanges = noteDraft.trim() != savedNote.orEmpty()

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
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.history_kcal, day.calories.roundToInt()),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = deltaLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = if (overTarget > 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Text(
                text = stringResource(
                    R.string.history_macros,
                    day.protein.roundToInt(),
                    day.carbs.roundToInt(),
                    day.fat.roundToInt(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = stringResource(R.string.history_note_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )

            if (isToday) {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = onNoteChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.history_note_placeholder)) },
                    minLines = 3,
                    maxLines = 6,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onSaveNote,
                        enabled = hasChanges && !isSavingNote,
                    ) {
                        Text(
                            text = if (isSavingNote) {
                                stringResource(R.string.history_note_saving)
                            } else {
                                stringResource(R.string.history_note_save)
                            },
                        )
                    }
                }
                if (hasNoteError) {
                    Text(
                        text = stringResource(R.string.history_note_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            } else {
                Text(
                    text = savedNote ?: stringResource(R.string.history_note_empty_past),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DaySummaryCardTodayPreview() {
    NutriTrackTheme {
        DaySummaryCard(
            day = DailyTotal(
                date = LocalDate.of(2026, 12, 13),
                calories = 1_850.0,
                protein = 120.0,
                carbs = 200.0,
                fat = 60.0,
                entryCount = 3,
            ),
            targetCalories = 2_000,
            isToday = true,
            noteDraft = "Long walk after lunch.",
            savedNote = "Long walk after lunch.",
            isSavingNote = false,
            hasNoteError = false,
            onNoteChange = {},
            onSaveNote = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DaySummaryCardPastPreview() {
    NutriTrackTheme {
        DaySummaryCard(
            day = DailyTotal(
                date = LocalDate.of(2026, 12, 11),
                calories = 2_300.0,
                protein = 140.0,
                carbs = 240.0,
                fat = 80.0,
                entryCount = 4,
            ),
            targetCalories = 2_000,
            isToday = false,
            noteDraft = "",
            savedNote = "Birthday dinner.",
            isSavingNote = false,
            hasNoteError = false,
            onNoteChange = {},
            onSaveNote = {},
        )
    }
}
