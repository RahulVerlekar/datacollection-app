package com.rahulverlekar.datacollection.presentation

import androidx.lifecycle.SavedStateHandle
import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.Submission
import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import com.rahulverlekar.datacollection.domain.usecase.SaveSubmissionUseCase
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
        val form = SubmissionFormViewModel(SaveSubmissionUseCase(FakeSubmissionRepository()), SavedStateHandle())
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
        val repository = object : SubmissionRepository {
            override fun observePendingCount() = flowOf(0)
            override fun observe(start: Long, endExclusive: Long) = emptyFlow<List<Submission>>()
            override suspend fun insert(submission: Submission, captureUri: String?) {
                if (++attempts == 1) throw IOException()
            }
        }
        val form = SubmissionFormViewModel(SaveSubmissionUseCase(repository), SavedStateHandle())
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
        val today = Submission("id", null, "Market", Outcome.Closed, null, "photos/shop.jpg", System.currentTimeMillis())
        var attempts = 0
        val repository = object : SubmissionRepository {
            override fun observePendingCount() = flowOf(0)
            override fun observe(start: Long, endExclusive: Long) = flow {
                if (++attempts == 1) throw IOException()
                emit(listOf(today, today.copy(createdAt = 0)).filter { it.createdAt in start until endExclusive })
            }
            override suspend fun insert(submission: Submission, captureUri: String?) = Unit
        }
        val list = SubmissionListViewModel(repository)
        assertEquals(UiState.Loading, list.state.value.entries)
        runCurrent()
        assertEquals(UiState.Error, list.state.value.entries)
        list.onIntent(ListIntent.Retry)
        assertEquals(UiState.Loading, list.state.value.entries)
        runCurrent()
        val expected = SubmissionRow("Market", Outcome.Closed, "", "photos/shop.jpg", today.createdAt, id = today.id)
        assertEquals(UiState.Success(listOf(expected)), list.state.value.entries)
    }
}
