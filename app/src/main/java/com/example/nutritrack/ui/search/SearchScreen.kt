package com.example.nutritrack.ui.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onFoodLogged: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnFoodLogged by rememberUpdatedState(onFoodLogged)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                SearchEvent.FoodLogged -> currentOnFoodLogged()
            }
        }
    }

    SearchContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onBack = onBack,
        onLogFood = viewModel::logFood,
        onClearSaveError = viewModel::clearSaveError,
        modifier = modifier,
    )
}
