package com.example.nutritrack.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import com.example.nutritrack.domain.model.FoodItem
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing
import kotlin.math.roundToInt

@Composable
fun LogFoodDialog(
    food: FoodItem,
    isSaving: Boolean,
    hasError: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var gramsText by rememberSaveable(food.id) { mutableStateOf(DEFAULT_GRAMS_TEXT) }
    val grams = gramsText.replace(',', '.').toDoubleOrNull()
    val isValid = grams != null && grams > 0.0

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = { Text(stringResource(R.string.search_log_title, food.name)) },
        text = {
            Column {
                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { value ->
                        gramsText = value.filter { it.isDigit() || it == '.' || it == ',' }
                    },
                    label = { Text(stringResource(R.string.search_grams_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    enabled = !isSaving,
                    isError = gramsText.isNotEmpty() && !isValid,
                )

                if (grams != null && isValid) {
                    val factor = grams / PER_100_GRAMS
                    Text(
                        text = stringResource(
                            R.string.search_preview_calories,
                            (food.caloriesPer100g * factor).roundToInt(),
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = Spacing.md),
                    )
                    Text(
                        text = stringResource(
                            R.string.search_macros_per_100g,
                            (food.proteinPer100g * factor).roundToInt(),
                            (food.carbsPer100g * factor).roundToInt(),
                            (food.fatPer100g * factor).roundToInt(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (hasError) {
                    Text(
                        text = stringResource(R.string.search_log_error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = Spacing.md),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { grams?.let(onConfirm) },
                enabled = isValid && !isSaving,
            ) {
                Text(
                    stringResource(
                        if (isSaving) R.string.search_logging else R.string.search_log_confirm,
                    ),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun LogFoodDialogPreview() {
    NutriTrackTheme {
        LogFoodDialog(
            food = FoodItem(
                id = "1",
                name = "Greek yogurt, plain",
                brand = "Acme",
                caloriesPer100g = 59.0,
                proteinPer100g = 10.0,
                carbsPer100g = 3.6,
                fatPer100g = 0.4,
            ),
            isSaving = false,
            hasError = false,
            onDismiss = {},
            onConfirm = {},
        )
    }
}

private const val DEFAULT_GRAMS_TEXT = "100"
private const val PER_100_GRAMS = 100.0
