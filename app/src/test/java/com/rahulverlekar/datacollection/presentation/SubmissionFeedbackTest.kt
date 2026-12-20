package com.rahulverlekar.datacollection.presentation

import androidx.lifecycle.SavedStateHandle
import com.rahulverlekar.datacollection.presentation.components.UiState
import com.rahulverlekar.datacollection.presentation.form.*
import com.rahulverlekar.datacollection.presentation.submissions.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SubmissionFeedbackTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun invalidDraftShowsErrorsUntilCorrected() {
        val form = SubmissionFormViewModel(InMemorySubmissions(), SavedStateHandle())
        form.onIntent(FormIntent.Save)
        assertTrue(form.state.value.shopError)
        assertTrue(form.state.value.outcomeError)
        form.onIntent(FormIntent.Shop("Market"))
        assertFalse(form.state.value.shopError)
        assertTrue(form.state.value.outcomeError)
        form.onIntent(FormIntent.SelectOutcome(Outcome.Successful))
        assertFalse(form.state.value.outcomeError)
    }

    @Test
    fun saveFailureRetainsDraftAndAllowsOneRetry() = runTest {
        var attempts = 0
        val store = object : SubmissionStore {
            override fun observe(start: Long, endExclusive: Long) = emptyFlow<List<SubmissionRow>>()
            override suspend fun add(row: SubmissionRow) {
                if (++attempts == 1) throw IOException()
            }
        }
        val form = SubmissionFormViewModel(store, SavedStateHandle())
        form.onIntent(FormIntent.Shop("Market"))
        form.onIntent(FormIntent.SelectOutcome(Outcome.FollowUp))
        form.onIntent(FormIntent.Photo("content://shop"))
        val draft = form.state.value
        repeat(2) { form.onIntent(FormIntent.Save) }
        assertTrue(form.state.value.isSaving)
        runCurrent()
        assertEquals(1, attempts)
        assertEquals(FormEffect.SaveFailed, form.effects.first())
        assertEquals(draft, form.state.value)
        form.onIntent(FormIntent.Save)
        runCurrent()
        assertEquals(FormEffect.Saved, form.effects.first())
        assertFalse(form.state.value.isSaving)
        assertEquals(2, attempts)
    }

    @Test
    fun retryReloadsOnlyTodaysRows() = runTest {
        val today = SubmissionRow("Market", Outcome.Closed, "", null, System.currentTimeMillis())
        var attempts = 0
        val store = object : SubmissionStore {
            override fun observe(start: Long, endExclusive: Long) = flow {
                if (++attempts == 1) throw IOException()
                emit(listOf(today, today.copy(time = 0)).filter { it.time in start until endExclusive })
            }
            override suspend fun add(row: SubmissionRow) = Unit
        }
        val list = SubmissionListViewModel(store)
        assertEquals(UiState.Loading, list.state.value.entries)
        runCurrent()
        assertEquals(UiState.Error, list.state.value.entries)
        list.onIntent(ListIntent.Retry)
        assertEquals(UiState.Loading, list.state.value.entries)
        runCurrent()
        assertEquals(UiState.Success(listOf(today)), list.state.value.entries)
    }
}
