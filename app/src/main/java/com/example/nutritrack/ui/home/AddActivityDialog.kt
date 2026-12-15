package com.example.nutritrack.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.nutritrack.R
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing

@Composable
fun AddActivityDialog(
    isSaving: Boolean,
    hasError: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (name: String, durationMinutes: Int, caloriesBurned: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var durationText by rememberSaveable { mutableStateOf("") }
    var caloriesText by rememberSaveable { mutableStateOf("") }

    val duration = durationText.toIntOrNull()
    val calories = caloriesText.toIntOrNull()
    val isValid = name.isNotBlank() &&
        duration != null && duration > 0 &&
        calories != null && calories > 0

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = {
            Text(
                text = stringResource(R.string.activity_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    ACTIVITY_PRESETS.forEach { preset ->
                        val label = stringResource(preset)
                        FilterChip(
                            selected = name == label,
                            onClick = { name = label },
                            enabled = !isSaving,
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.activity_name_label)) },
                    placeholder = { Text(stringResource(R.string.activity_name_placeholder)) },
                    singleLine = true,
                    enabled = !isSaving,
                )

                OutlinedTextField(
                    value = durationText,
                    onValueChange = { value ->
                        durationText = value.filter(Char::isDigit).take(MAX_DIGITS_MINUTES)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.activity_duration_label)) },
                    singleLine = true,
                    enabled = !isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = durationText.isNotEmpty() && (duration == null || duration <= 0),
                )

                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { value ->
                        caloriesText = value.filter(Char::isDigit).take(MAX_DIGITS_CALORIES)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.activity_calories_label)) },
                    singleLine = true,
                    enabled = !isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = caloriesText.isNotEmpty() && (calories == null || calories <= 0),
                )

                if (hasError) {
                    Text(
                        text = stringResource(R.string.activity_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val durationMinutes = durationText.toIntOrNull()
                    val burnedCalories = caloriesText.toIntOrNull()
                    if (
                        name.isNotBlank() &&
                        durationMinutes != null && durationMinutes > 0 &&
                        burnedCalories != null && burnedCalories > 0
                    ) {
                        onConfirm(name, durationMinutes, burnedCalories)
                    }
                },
                enabled = isValid && !isSaving,
            ) {
                Text(
                    text = stringResource(
                        if (isSaving) R.string.activity_saving else R.string.activity_save,
                    ),
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
            ) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun AddActivityDialogPreview() {
    NutriTrackTheme {
        AddActivityDialog(
            isSaving = false,
            hasError = false,
            onDismiss = {},
            onConfirm = { _, _, _ -> },
        )
    }
}

private val ACTIVITY_PRESETS = listOf(
    R.string.activity_preset_running,
    R.string.activity_preset_walking,
    R.string.activity_preset_cycling,
    R.string.activity_preset_strength,
    R.string.activity_preset_yoga,
)

private const val MAX_DIGITS_MINUTES = 4
private const val MAX_DIGITS_CALORIES = 5
