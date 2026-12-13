package com.example.nutritrack.ui.search

import androidx.compose.runtime.Immutable
import com.example.nutritrack.domain.model.FoodItem

@Immutable
data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val isSaving: Boolean = false,
    val results: List<FoodItem> = emptyList(),
    val hasSearched: Boolean = false,
    val hasSearchError: Boolean = false,
    val hasSaveError: Boolean = false,
)
