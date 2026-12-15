package com.example.nutritrack.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritrack.data.repository.ActivityRepository
import com.example.nutritrack.data.repository.FoodRepository
import com.example.nutritrack.domain.model.Activity
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.toNutritionTotals
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: FoodRepository,
    private val activityRepository: ActivityRepository,
    private val clock: Clock,
) : ViewModel() {

    private val isSavingActivity = MutableStateFlow(false)
    private val hasActivityError = MutableStateFlow(false)

    private val _events = MutableSharedFlow<HomeEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    /**
     * Emits the current date immediately and then re-checks every minute so the
     * diary rolls over to the new day if the app stays open past midnight.
     */
    private val todayFlow = flow {
        while (true) {
            emit(LocalDate.now(clock))
            delay(DATE_REFRESH_MILLIS)
        }
    }.distinctUntilChanged()

    val uiState: StateFlow<HomeUiState> = todayFlow
        .flatMapLatest { date ->
            val weekStart = date.minusDays(WEEK_DAYS - 1)
            combine(
                repository.observeEntries(date),
                activityRepository.observeActivities(date),
                activityRepository.observeDailyActivityTotals(weekStart, date.plusDays(1)),
            ) { entries, activities, weekDays ->
                HomeUiState(
                    dateLabel = formatDate(date),
                    entries = entries,
                    totals = entries.toNutritionTotals(),
                    activities = activities,
                    weekDays = weekDays,
                )
            }
        }
        .catch { error ->
            Log.e(TAG, "Failed to observe today's dashboard", error)
            emit(HomeUiState(hasError = true))
        }
        .combine(isSavingActivity) { state, saving ->
            state.copy(isSavingActivity = saving)
        }
        .combine(hasActivityError) { state, error ->
            state.copy(hasActivityError = error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(dateLabel = formatDate(LocalDate.now(clock))),
        )

    fun addActivity(name: String, durationMinutes: Int, caloriesBurned: Int) {
        val trimmed = name.trim()
        if (isSavingActivity.value) return
        if (trimmed.isEmpty() || durationMinutes <= 0 || caloriesBurned <= 0) return

        viewModelScope.launch {
            isSavingActivity.value = true
            hasActivityError.value = false
            try {
                activityRepository.addActivity(trimmed, durationMinutes, caloriesBurned)
                _events.tryEmit(HomeEvent.ActivityAdded)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Log.e(TAG, "Failed to add activity", error)
                hasActivityError.value = true
            } finally {
                isSavingActivity.value = false
            }
        }
    }

    fun deleteActivity(activity: Activity) {
        viewModelScope.launch {
            try {
                activityRepository.deleteActivity(activity)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Log.e(TAG, "Failed to delete activity", error)
            }
        }
    }

    fun clearActivityError() {
        hasActivityError.value = false
    }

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
        const val WEEK_DAYS = 7L
    }
}

sealed interface HomeEvent {
    data object ActivityAdded : HomeEvent
}

/**
 * Formats with the locale that is current at call time, so the label follows a
 * locale change instead of freezing the one captured when the ViewModel was built.
 */
private fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()))

private const val DATE_PATTERN = "EEEE, MMMM d"
