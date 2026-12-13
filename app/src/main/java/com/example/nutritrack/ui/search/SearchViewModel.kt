package com.example.nutritrack.ui.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritrack.data.repository.FoodRepository
import com.example.nutritrack.domain.model.FoodItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: FoodRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SearchEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<SearchEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            queryFlow
                .debounce(SEARCH_DEBOUNCE_MILLIS)
                .distinctUntilChanged()
                .collectLatest { rawQuery ->
                    val query = rawQuery.trim()
                    if (query.length < MIN_QUERY_LENGTH) {
                        _uiState.update {
                            it.copy(
                                isSearching = false,
                                results = emptyList(),
                                hasSearched = false,
                                hasSearchError = false,
                            )
                        }
                        return@collectLatest
                    }

                    _uiState.update { it.copy(isSearching = true, hasSearchError = false) }
                    repository.searchFoods(query)
                        .onSuccess { foods ->
                            _uiState.update {
                                it.copy(
                                    isSearching = false,
                                    results = foods,
                                    hasSearched = true,
                                )
                            }
                        }
                        .onFailure { error ->
                            Log.e(TAG, "Food search failed", error)
                            _uiState.update {
                                it.copy(
                                    isSearching = false,
                                    results = emptyList(),
                                    hasSearched = true,
                                    hasSearchError = true,
                                )
                            }
                        }
                }
        }
    }

    fun onQueryChange(query: String) {
        queryFlow.value = query
        _uiState.update { it.copy(query = query, hasSearchError = false, hasSaveError = false) }
    }

    fun logFood(food: FoodItem, grams: Double) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, hasSaveError = false) }
            try {
                repository.addEntry(food, grams)
                _uiState.update { it.copy(isSaving = false) }
                _events.tryEmit(SearchEvent.FoodLogged)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Log.e(TAG, "Failed to add food entry", error)
                _uiState.update { it.copy(isSaving = false, hasSaveError = true) }
            }
        }
    }

    fun clearSaveError() {
        _uiState.update { it.copy(hasSaveError = false) }
    }

    private companion object {
        const val TAG = "SearchViewModel"
        const val SEARCH_DEBOUNCE_MILLIS = 350L
        const val MIN_QUERY_LENGTH = 2
    }
}

sealed interface SearchEvent {
    data object FoodLogged : SearchEvent
}
