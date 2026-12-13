package com.example.nutritrack.ui.history

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritrack.data.repository.FoodRepository
import com.example.nutritrack.domain.model.DailyTotal
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: FoodRepository,
    clock: Clock,
) : ViewModel() {

    private val today: LocalDate = LocalDate.now(clock)
    private val windowStart: LocalDate = today.minusDays(HISTORY_DAYS - 1L)

    private val selectedDate = MutableStateFlow(today)
    private val noteDraft = MutableStateFlow("")
    private val savedNote = MutableStateFlow<String?>(null)
    private val isSavingNote = MutableStateFlow(false)
    private val hasHistoryError = MutableStateFlow(false)
    private val hasNoteError = MutableStateFlow(false)

    private val days: StateFlow<List<DailyTotal>> =
        repository.observeDailyTotals(windowStart, today.plusDays(1))
            .catch { error ->
                Log.e(TAG, "Failed to observe daily totals", error)
                hasHistoryError.value = true
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList(),
            )

    init {
        viewModelScope.launch {
            selectedDate
                .flatMapLatest { date ->
                    repository.observeDailyNote(date)
                        .map { note -> date to note }
                        .catch { error ->
                            Log.e(TAG, "Failed to observe daily note", error)
                            emit(date to null)
                        }
                }
                .collect { (date, note) ->
                    if (date == selectedDate.value) {
                        savedNote.value = note
                        noteDraft.value = note.orEmpty()
                    }
                }
        }
    }

    val uiState: StateFlow<HistoryUiState> =
        combine(
            days,
            selectedDate,
            noteDraft,
            savedNote,
            isSavingNote,
        ) { days, selected, draft, saved, saving ->
            HistoryUiState(
                days = days,
                selectedDate = selected,
                today = today,
                noteDraft = draft,
                savedNote = saved,
                isSavingNote = saving,
            )
        }
            .combine(hasHistoryError) { state, hasError ->
                state.copy(hasHistoryError = hasError)
            }
            .combine(hasNoteError) { state, hasError ->
                state.copy(hasNoteError = hasError)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = HistoryUiState(selectedDate = today, today = today),
            )

    /** Selects [date] when it has entries, or when it is today. */
    fun selectDay(date: LocalDate) {
        val day = days.value.firstOrNull { it.date == date }
        val isSelectable = date == today || day?.hasEntries == true
        if (isSelectable) {
            selectedDate.value = date
        }
    }

    fun onNoteChange(text: String) {
        if (selectedDate.value != today) return
        hasNoteError.value = false
        noteDraft.value = text
    }

    fun saveNote() {
        val date = selectedDate.value
        if (date != today) return

        viewModelScope.launch {
            isSavingNote.value = true
            hasNoteError.value = false
            val trimmed = noteDraft.value.trim()
            try {
                repository.saveDailyNote(date, trimmed)
                if (selectedDate.value == date) {
                    noteDraft.value = trimmed
                    savedNote.value = trimmed.ifEmpty { null }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Log.e(TAG, "Failed to save daily note", error)
                hasNoteError.value = true
            } finally {
                isSavingNote.value = false
            }
        }
    }

    private companion object {
        const val TAG = "HistoryViewModel"
        const val HISTORY_DAYS = 7L
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
