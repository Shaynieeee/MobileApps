package com.example.nutritrack.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeScreen(
    onAddFood: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddActivity by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                HomeEvent.ActivityAdded -> showAddActivity = false
            }
        }
    }

    HomeContent(
        uiState = uiState,
        onAddFood = onAddFood,
        onDeleteEntry = viewModel::deleteEntry,
        onAddActivity = {
            viewModel.clearActivityError()
            showAddActivity = true
        },
        onDeleteActivity = viewModel::deleteActivity,
        modifier = modifier,
    )

    if (showAddActivity) {
        AddActivityDialog(
            isSaving = uiState.isSavingActivity,
            hasError = uiState.hasActivityError,
            onDismiss = {
                if (!uiState.isSavingActivity) {
                    showAddActivity = false
                    viewModel.clearActivityError()
                }
            },
            onConfirm = { name, durationMinutes, caloriesBurned ->
                viewModel.addActivity(name, durationMinutes, caloriesBurned)
            },
        )
    }
}
