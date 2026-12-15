package com.example.nutritrack.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.nutritrack.R
import com.example.nutritrack.domain.model.FoodItem
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing
import kotlin.math.roundToInt

@Composable
fun FoodResultRow(
    food: FoodItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionLabel = stringResource(R.string.search_log_title, food.name)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = actionLabel,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {},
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
                text = food.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!food.brand.isNullOrBlank()) {
                Text(
                    text = food.brand,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            Text(
                text = stringResource(
                    R.string.search_per_100g,
                    food.caloriesPer100g.roundToInt(),
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = stringResource(
                    R.string.search_macros_per_100g,
                    food.proteinPer100g.roundToInt(),
                    food.carbsPer100g.roundToInt(),
                    food.fatPer100g.roundToInt(),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FoodResultRowPreview() {
    NutriTrackTheme {
        FoodResultRow(
            food = FoodItem(
                id = "1",
                name = "Greek yogurt, plain",
                brand = "Acme",
                caloriesPer100g = 59.0,
                proteinPer100g = 10.0,
                carbsPer100g = 3.6,
                fatPer100g = 0.4,
            ),
            onClick = {},
            modifier = Modifier.padding(Spacing.lg),
        )
    }
}
