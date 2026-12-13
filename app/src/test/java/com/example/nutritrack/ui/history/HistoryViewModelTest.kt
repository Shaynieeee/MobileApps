package com.example.nutritrack.ui.history

import app.cash.turbine.test
import com.example.nutritrack.data.repository.FoodRepository
import com.example.nutritrack.domain.model.DailyTotal
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.model.FoodItem
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val today = LocalDate.of(2026, 12, 13)
    private val yesterday = today.minusDays(1)
    private val clock = Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `defaults to today and shows its total`() = runTest(testDispatcher) {
        val repository = FakeHistoryRepository().apply {
            totals.value = week().map {
                if (it.date == today) it.copy(calories = 750.0, entryCount = 2) else it
            }
        }
        val viewModel = HistoryViewModel(repository, clock)

        viewModel.uiState.test {
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertEquals(today, state.selectedDate)
            assertTrue(state.isToday)
            assertEquals(750, state.selectedCalories)
            assertEquals(2, state.selectedDay?.entryCount)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `selecting a past day with entries updates the summary`() = runTest(testDispatcher) {
        val repository = FakeHistoryRepository().apply {
            totals.value = week().map {
                if (it.date == yesterday) it.copy(calories = 420.0, entryCount = 1) else it
            }
        }
        val viewModel = HistoryViewModel(repository, clock)

        viewModel.uiState.test {
            advanceUntilIdle()

            viewModel.selectDay(yesterday)
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertEquals(yesterday, state.selectedDate)
            assertFalse(state.isToday)
            assertEquals(420, state.selectedCalories)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `an empty past day cannot be selected`() = runTest(testDispatcher) {
        val viewModel = HistoryViewModel(FakeHistoryRepository().apply { totals.value = week() }, clock)

        viewModel.uiState.test {
            advanceUntilIdle()

            viewModel.selectDay(yesterday)
            advanceUntilIdle()

            assertEquals(today, expectMostRecentItem().selectedDate)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `today stays selectable when it has no entries`() = runTest(testDispatcher) {
        val repository = FakeHistoryRepository().apply {
            totals.value = week().map {
                if (it.date == yesterday) it.copy(calories = 100.0, entryCount = 1) else it
            }
        }
        val viewModel = HistoryViewModel(repository, clock)

        viewModel.uiState.test {
            advanceUntilIdle()

            viewModel.selectDay(yesterday)
            advanceUntilIdle()
            viewModel.selectDay(today)
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertEquals(today, state.selectedDate)
            assertEquals(0, state.selectedCalories)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `saving a note trims whitespace`() = runTest(testDispatcher) {
        val repository = FakeHistoryRepository()
        val viewModel = HistoryViewModel(repository, clock)

        viewModel.uiState.test {
            advanceUntilIdle()

            viewModel.onNoteChange("  felt good  ")
            viewModel.saveNote()
            advanceUntilIdle()

            assertEquals(listOf(today to "felt good"), repository.savedNotes)
            val state = expectMostRecentItem()
            assertEquals("felt good", state.noteDraft)
            assertEquals("felt good", state.savedNote)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `saving an empty note removes it`() = runTest(testDispatcher) {
        val repository = FakeHistoryRepository().apply {
            noteFlow(today).value = "old note"
        }
        val viewModel = HistoryViewModel(repository, clock)

        viewModel.uiState.test {
            advanceUntilIdle()
            assertEquals("old note", expectMostRecentItem().noteDraft)

            viewModel.onNoteChange("   ")
            viewModel.saveNote()
            advanceUntilIdle()

            assertEquals(listOf(today to ""), repository.savedNotes)
            val state = expectMostRecentItem()
            assertEquals("", state.noteDraft)
            assertNull(state.savedNote)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a failed save keeps the draft and reports the error`() = runTest(testDispatcher) {
        val repository = FakeHistoryRepository().apply {
            saveError = IllegalStateException("disk full")
        }
        val viewModel = HistoryViewModel(repository, clock)

        viewModel.uiState.test {
            advanceUntilIdle()

            viewModel.onNoteChange("keep me")
            viewModel.saveNote()
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertTrue(state.hasNoteError)
            assertEquals("keep me", state.noteDraft)
            assertFalse(state.isSavingNote)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a past day cannot be edited`() = runTest(testDispatcher) {
        val repository = FakeHistoryRepository().apply {
            totals.value = week().map {
                if (it.date == yesterday) it.copy(calories = 100.0, entryCount = 1) else it
            }
        }
        val viewModel = HistoryViewModel(repository, clock)

        viewModel.uiState.test {
            advanceUntilIdle()

            viewModel.selectDay(yesterday)
            advanceUntilIdle()
            viewModel.onNoteChange("not allowed")
            viewModel.saveNote()
            advanceUntilIdle()

            assertTrue(repository.savedNotes.isEmpty())
            assertEquals("", expectMostRecentItem().noteDraft)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a totals failure is surfaced instead of an empty week`() = runTest(testDispatcher) {
        val repository = FakeHistoryRepository().apply {
            totalsError = IllegalStateException("database closed")
        }
        val viewModel = HistoryViewModel(repository, clock)

        viewModel.uiState.test {
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertTrue(state.hasHistoryError)
            assertTrue(state.days.isEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun week(): List<DailyTotal> = (6 downTo 0).map { offset ->
        DailyTotal(date = today.minusDays(offset.toLong()))
    }

    private class FakeHistoryRepository : FoodRepository {

        val totals = MutableStateFlow<List<DailyTotal>>(emptyList())
        val savedNotes = mutableListOf<Pair<LocalDate, String>>()
        var totalsError: Exception? = null
        var saveError: Exception? = null

        private val noteFlows = mutableMapOf<LocalDate, MutableStateFlow<String?>>()

        fun noteFlow(date: LocalDate): MutableStateFlow<String?> =
            noteFlows.getOrPut(date) { MutableStateFlow(null) }

        override fun observeEntries(date: LocalDate): Flow<List<FoodEntry>> = flowOf(emptyList())

        override fun observeDailyTotals(
            startDate: LocalDate,
            endDateExclusive: LocalDate,
        ): Flow<List<DailyTotal>> {
            val error = totalsError
            return if (error == null) totals else flow { throw error }
        }

        override fun observeDailyNote(date: LocalDate): Flow<String?> = noteFlow(date)

        override suspend fun saveDailyNote(date: LocalDate, text: String) {
            saveError?.let { throw it }
            savedNotes += date to text
            noteFlow(date).value = text.ifEmpty { null }
        }

        override suspend fun addEntry(food: FoodItem, grams: Double) = Unit

        override suspend fun deleteEntry(entry: FoodEntry) = Unit

        override suspend fun searchFoods(query: String): Result<List<FoodItem>> =
            Result.success(emptyList())
    }
}
