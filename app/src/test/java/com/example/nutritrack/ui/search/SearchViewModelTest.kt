package com.example.nutritrack.ui.search

import app.cash.turbine.test
import com.example.nutritrack.data.repository.FoodRepository
import com.example.nutritrack.domain.model.DailyTotal
import com.example.nutritrack.domain.model.FoodEntry
import com.example.nutritrack.domain.model.FoodItem
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search runs once the debounce window elapses`() = runTest(testDispatcher) {
        val repository = FakeFoodRepository()
        val viewModel = SearchViewModel(repository)

        viewModel.onQueryChange("yogurt")
        advanceTimeBy(DEBOUNCE_MILLIS + 1)
        advanceUntilIdle()

        assertEquals(1, repository.searchCount)
        assertEquals(listOf(YOGURT), viewModel.uiState.value.results)
        assertTrue(viewModel.uiState.value.hasSearched)
    }

    @Test
    fun `short queries are not sent to the network`() = runTest(testDispatcher) {
        val repository = FakeFoodRepository()
        val viewModel = SearchViewModel(repository)

        viewModel.onQueryChange("y")
        advanceTimeBy(DEBOUNCE_MILLIS + 1)
        advanceUntilIdle()

        assertEquals(0, repository.searchCount)
        assertTrue(viewModel.uiState.value.results.isEmpty())
    }

    @Test
    fun `logging a food saves it and emits FoodLogged`() = runTest(testDispatcher) {
        val repository = FakeFoodRepository()
        val viewModel = SearchViewModel(repository)

        viewModel.events.test {
            viewModel.logFood(YOGURT, grams = 150.0)
            advanceUntilIdle()

            assertEquals(SearchEvent.FoodLogged, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(listOf(YOGURT to 150.0), repository.saved)
    }

    private class FakeFoodRepository(
        private val results: List<FoodItem> = listOf(YOGURT),
    ) : FoodRepository {

        var searchCount = 0
            private set

        val saved = mutableListOf<Pair<FoodItem, Double>>()

        override fun observeEntries(date: LocalDate): Flow<List<FoodEntry>> = flowOf(emptyList())

        override fun observeDailyTotals(
            startDate: LocalDate,
            endDateExclusive: LocalDate,
        ): Flow<List<DailyTotal>> = flowOf(emptyList())

        override fun observeDailyNote(date: LocalDate): Flow<String?> = flowOf(null)

        override suspend fun saveDailyNote(date: LocalDate, text: String) = Unit

        override suspend fun addEntry(food: FoodItem, grams: Double) {
            saved += food to grams
        }

        override suspend fun deleteEntry(entry: FoodEntry) = Unit

        override suspend fun searchFoods(query: String): Result<List<FoodItem>> {
            searchCount++
            return Result.success(results)
        }
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 350L
    }
}

private val YOGURT = FoodItem(
    id = "1",
    name = "Greek yogurt",
    brand = "Acme",
    caloriesPer100g = 59.0,
    proteinPer100g = 10.0,
    carbsPer100g = 3.6,
    fatPer100g = 0.4,
)
