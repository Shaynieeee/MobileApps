package com.example.nutritrack.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritrack.data.repository.FoodRepository
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.toNutritionTotals
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: FoodRepository,
) : ViewModel() {

    /**
     * Emits the current date immediately and then re-checks every minute so the
     * diary rolls over to the new day if the app stays open past midnight.
     */
    private val todayFlow = flow {
        while (true) {
            emit(LocalDate.now())
            delay(DATE_REFRESH_MILLIS)
        }
    }.distinctUntilChanged()

    val uiState: StateFlow<HomeUiState> = todayFlow
        .flatMapLatest { date ->
            repository.observeEntries(date).map { entries ->
                HomeUiState(
                    dateLabel = formatDate(date),
                    entries = entries,
                    totals = entries.toNutritionTotals(),
                )
            }
        }
        .catch { error ->
            Log.e(TAG, "Failed to observe today's food entries", error)
            emit(HomeUiState(hasError = true))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(dateLabel = formatDate(LocalDate.now())),
        )

    fun deleteEntry(entry: FoodEntry) {
        viewModelScope.launch {
            try {
                repository.deleteEntry(entry)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Log.e(TAG, "Failed to delete food entry", error)
            }
        }
    }

    private companion object {
        const val TAG = "HomeViewModel"
        const val DATE_REFRESH_MILLIS = 60_000L
    }
}

/**
 * Formats with the locale that is current at call time, so the label follows a
 * locale change instead of freezing the one captured when the ViewModel was built.
 */
private fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()))

private const val DATE_PATTERN = "EEEE, MMMM d"
