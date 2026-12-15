package com.example.nutritrack.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.nutritrack.R
import com.example.nutritrack.domain.model.FoodItem
import com.example.nutritrack.ui.theme.NutriTrackTheme
import com.example.nutritrack.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchContent(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onLogFood: (FoodItem, Double) -> Unit,
    onClearSaveError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFoodId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedFood = uiState.results.firstOrNull { it.id == selectedFoodId }
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.search_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.search_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
                label = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.search_clear),
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    uiState.isSearching -> SearchStatusMessage(
                        text = stringResource(R.string.loading),
                        showProgress = true,
                    )

                    uiState.hasSearchError -> SearchStatusMessage(
                        text = stringResource(R.string.search_error),
                    )

                    uiState.hasSearched && uiState.results.isEmpty() -> SearchStatusMessage(
                        text = stringResource(R.string.search_empty),
                    )

                    uiState.results.isEmpty() -> SearchStatusMessage(
                        text = stringResource(R.string.search_hint),
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = Spacing.lg,
                            end = Spacing.lg,
                            top = Spacing.sm,
                            bottom = Spacing.xl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        items(
                            items = uiState.results,
                            key = { it.id },
                            contentType = { "food" },
                        ) { food ->
                            FoodResultRow(
                                food = food,
                                onClick = {
                                    focusManager.clearFocus()
                                    onClearSaveError()
                                    selectedFoodId = food.id
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedFood != null) {
        LogFoodDialog(
            food = selectedFood,
            isSaving = uiState.isSaving,
            hasError = uiState.hasSaveError,
            onDismiss = {
                if (!uiState.isSaving) {
                    selectedFoodId = null
                    onClearSaveError()
                }
            },
            onConfirm = { grams -> onLogFood(selectedFood, grams) },
        )
    }
}

@Composable
private fun SearchStatusMessage(
    text: String,
    modifier: Modifier = Modifier,
    showProgress: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (showProgress) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(Spacing.md))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchContentPreview() {
    NutriTrackTheme {
        SearchContent(
            uiState = SearchUiState(
                query = "yogurt",
                hasSearched = true,
                results = listOf(
                    FoodItem(
                        id = "1",
                        name = "Greek yogurt, plain",
                        brand = "Acme",
                        caloriesPer100g = 59.0,
                        proteinPer100g = 10.0,
                        carbsPer100g = 3.6,
                        fatPer100g = 0.4,
                    ),
                    FoodItem(
                        id = "2",
                        name = "Strawberry yogurt",
                        brand = null,
                        caloriesPer100g = 95.0,
                        proteinPer100g = 3.2,
                        carbsPer100g = 14.0,
                        fatPer100g = 2.5,
                    ),
                ),
            ),
            onQueryChange = {},
            onBack = {},
            onLogFood = { _, _ -> },
            onClearSaveError = {},
        )
    }
}
