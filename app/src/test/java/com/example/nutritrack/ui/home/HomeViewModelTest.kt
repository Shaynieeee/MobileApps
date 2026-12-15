package com.example.nutritrack.ui.home

import app.cash.turbine.test
import com.example.nutritrack.data.repository.ActivityRepository
import com.example.nutritrack.data.repository.FoodRepository
import com.example.nutritrack.domain.model.Activity
import com.example.nutritrack.domain.model.DailyActivityTotal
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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val today = LocalDate.of(2026, 12, 15)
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
    fun `loads today's diary and activity summary`() = runTest(testDispatcher) {
        val food = FakeFoodRepository().apply {
            entries.value = listOf(
                FoodEntry(
                    id = 1,
                    name = "Oats",
                    brand = null,
                    grams = 80.0,
                    calories = 300.0,
                    protein = 10.0,
                    carbs = 50.0,
                    fat = 6.0,
                    loggedAtEpochMillis = 0L,
                ),
            )
        }
        val activities = FakeActivityRepository().apply {
            todaysActivities.value = listOf(
                Activity(
                    id = 1,
                    name = "Running",
                    durationMinutes = 30,
                    caloriesBurned = 320,
                    loggedAtEpochMillis = 0L,
                ),
            )
            weeklyTotals.value = listOf(
                DailyActivityTotal(today, minutes = 30, caloriesBurned = 320, activityCount = 1),
            )
        }
        val viewModel = HomeViewModel(food, activities, clock)

        viewModel.uiState.test {
            runCurrent()
            val state = expectMostRecentItem()
            assertEquals(1, state.entries.size)
            assertEquals(300.0, state.totals.calories, 0.001)
            assertEquals(1, state.activities.size)
            assertEquals(320, state.burnedToday)
            assertEquals(320, state.weeklyBurned)
            assertEquals(today.minusDays(6), activities.weeklyStart)
            assertEquals(today.plusDays(1), activities.weeklyEndExclusive)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `adding an activity saves it and emits the close event`() = runTest(testDispatcher) {
        val activities = FakeActivityRepository()
        val viewModel = HomeViewModel(FakeFoodRepository(), activities, clock)

        viewModel.events.test {
            viewModel.addActivity("  Running  ", 30, 250)
            runCurrent()

            assertEquals(listOf(Triple("Running", 30, 250)), activities.added)
            assertEquals(HomeEvent.ActivityAdded, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `invalid activity input is ignored`() = runTest(testDispatcher) {
        val activities = FakeActivityRepository()
        val viewModel = HomeViewModel(FakeFoodRepository(), activities, clock)

        viewModel.addActivity("   ", 30, 250)
        viewModel.addActivity("Running", 0, 250)
        viewModel.addActivity("Running", 30, 0)
        runCurrent()

        assertTrue(activities.added.isEmpty())
    }

    @Test
    fun `a failed activity save sets the error without clearing the dialog`() = runTest(testDispatcher) {
        val activities = FakeActivityRepository().apply {
            addError = IllegalStateException("disk full")
        }
        val viewModel = HomeViewModel(FakeFoodRepository(), activities, clock)

        viewModel.uiState.test {
            runCurrent()
            viewModel.addActivity("Running", 30, 250)
            runCurrent()

            val state = expectMostRecentItem()
            assertTrue(state.hasActivityError)
            assertFalse(state.isSavingActivity)
            assertTrue(activities.added.isEmpty())

            viewModel.clearActivityError()
            runCurrent()
            assertFalse(expectMostRecentItem().hasActivityError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleting an activity forwards to the repository`() = runTest(testDispatcher) {
        val activities = FakeActivityRepository()
        val viewModel = HomeViewModel(FakeFoodRepository(), activities, clock)
        val activity = Activity(
            id = 7,
            name = "Yoga",
            durationMinutes = 20,
            caloriesBurned = 90,
            loggedAtEpochMillis = 0L,
        )

        viewModel.deleteActivity(activity)
        runCurrent()

        assertEquals(listOf(activity), activities.deleted)
    }

    private class FakeFoodRepository : FoodRepository {
        val entries = MutableStateFlow<List<FoodEntry>>(emptyList())

        override fun observeEntries(date: LocalDate): Flow<List<FoodEntry>> = entries

        override fun observeDailyTotals(
            startDate: LocalDate,
            endDateExclusive: LocalDate,
        ): Flow<List<DailyTotal>> = flowOf(emptyList())

        override fun observeDailyNote(date: LocalDate): Flow<String?> = flowOf(null)

        override suspend fun addEntry(food: FoodItem, grams: Double) = Unit

        override suspend fun deleteEntry(entry: FoodEntry) = Unit

        override suspend fun saveDailyNote(date: LocalDate, text: String) = Unit

        override suspend fun searchFoods(query: String): Result<List<FoodItem>> =
            Result.success(emptyList())
    }

    private class FakeActivityRepository : ActivityRepository {
        val todaysActivities = MutableStateFlow<List<Activity>>(emptyList())
        val weeklyTotals = MutableStateFlow<List<DailyActivityTotal>>(emptyList())
        val added = mutableListOf<Triple<String, Int, Int>>()
        val deleted = mutableListOf<Activity>()
        var addError: Exception? = null
        var weeklyStart: LocalDate? = null
        var weeklyEndExclusive: LocalDate? = null

        override fun observeActivities(date: LocalDate): Flow<List<Activity>> = todaysActivities

        override fun observeDailyActivityTotals(
            startDate: LocalDate,
            endDateExclusive: LocalDate,
        ): Flow<List<DailyActivityTotal>> {
            weeklyStart = startDate
            weeklyEndExclusive = endDateExclusive
            return weeklyTotals
        }

        override suspend fun addActivity(
            name: String,
            durationMinutes: Int,
            caloriesBurned: Int,
        ): Long {
            addError?.let { throw it }
            added += Triple(name, durationMinutes, caloriesBurned)
            return added.size.toLong()
        }

        override suspend fun deleteActivity(activity: Activity) {
            deleted += activity
        }
    }
}
