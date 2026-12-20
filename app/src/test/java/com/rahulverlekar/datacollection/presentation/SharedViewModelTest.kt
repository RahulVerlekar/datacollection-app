package com.rahulverlekar.datacollection.presentation

import androidx.lifecycle.viewModelScope
import com.rahulverlekar.datacollection.domain.connectivity.ConnectivityObserver
import com.rahulverlekar.datacollection.domain.connectivity.NetworkStatus
import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.Submission
import com.rahulverlekar.datacollection.domain.usecase.ObservePendingCountUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SharedViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val network = MutableStateFlow(NetworkStatus.UNKNOWN)
    private val repository = FakeSubmissionRepository()
    private lateinit var model: SharedViewModel
    private val state get() = model.state.value

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        model = SharedViewModel(ConnectivityObserver { network }, ObservePendingCountUseCase(repository))
    }

    @After fun tearDown() {
        model.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    private fun TestScope.start(status: NetworkStatus, count: Int = 1) {
        network.value = status
        repository.items.value = List(count) { Submission("id$it", null, "Shop", Outcome.Closed, null, null, 1) }
        runCurrent()
    }

    private fun TestScope.change(status: NetworkStatus) {
        network.value = status
        advanceTimeBy(2_000)
        runCurrent()
    }

    @Test fun onlineLaunchWaitsForManualTap() = runTest {
        start(NetworkStatus.ONLINE, 3)
        assertEquals(3, state.pendingCount)
        assertFalse(state.showConfirmation)
        model.onIntent(SharedIntent.ShowPending)
        assertTrue(state.showConfirmation)
        model.onIntent(SharedIntent.ShowMessage("Saved"))
        assertTrue(state.showConfirmation)
        repository.items.value = emptyList()
        runCurrent()
        assertFalse(state.showConfirmation)
    }

    @Test fun laterSuppressesNewSavesAndUploadSuccessUntilRestoration() = runTest {
        start(NetworkStatus.OFFLINE)
        change(NetworkStatus.ONLINE)
        assertTrue(state.showConfirmation)
        model.onIntent(SharedIntent.Later)
        repository.items.value += repository.items.value.first().copy(id = "new")
        runCurrent()
        model.onIntent(SharedIntent.OnlineUploadSucceeded)
        assertEquals(2, state.pendingCount)
        assertFalse(state.showConfirmation)
        change(NetworkStatus.OFFLINE)
        change(NetworkStatus.ONLINE)
        assertTrue(state.showConfirmation)
    }

    @Test fun manualTapOverridesLaterAndSyncRequestIsOneShot() = runTest {
        start(NetworkStatus.ONLINE)
        model.onIntent(SharedIntent.OnlineUploadSucceeded)
        assertTrue(state.showConfirmation)
        model.onIntent(SharedIntent.Later)
        model.onIntent(SharedIntent.ShowPending)
        assertTrue(state.showConfirmation)
        repeat(2) { model.onIntent(SharedIntent.SyncNow) }
        assertEquals(SharedEffect.RequestBatchSync, model.effects.first())
        assertNull(withTimeoutOrNull(50) { model.effects.first() })
        assertEquals(1, state.pendingCount)
    }

    @Test fun offlineAllowsInspectionButNoSyncRequest() = runTest {
        start(NetworkStatus.OFFLINE)
        model.onIntent(SharedIntent.ShowPending)
        model.onIntent(SharedIntent.SyncNow)
        assertTrue(state.showConfirmation)
        assertNull(withTimeoutOrNull(50) { model.effects.first() })
    }

    @Test fun briefTransportHandoverDoesNotResetLater() = runTest {
        start(NetworkStatus.ONLINE)
        model.onIntent(SharedIntent.ShowPending)
        model.onIntent(SharedIntent.Later)
        network.value = NetworkStatus.OFFLINE
        advanceTimeBy(500)
        change(NetworkStatus.ONLINE)
        assertEquals(SyncPrompt.Deferred, state.prompt)
    }

    @Test fun reconnectWithNoPendingDoesNotPromptOnNextLocalSave() = runTest {
        start(NetworkStatus.OFFLINE, 0)
        change(NetworkStatus.ONLINE)
        start(NetworkStatus.ONLINE)
        assertFalse(state.showConfirmation)
    }

    @Test
    fun staleDismissalDoesNotClearNewMessage() {
        model.onIntent(SharedIntent.ShowMessage("First"))
        model.onIntent(SharedIntent.ShowMessage("Second"))
        model.onIntent(SharedIntent.MessageDismissed("First"))
        assertEquals("Second", model.state.value.message)
        model.onIntent(SharedIntent.MessageDismissed("Second"))
        assertNull(model.state.value.message)
    }

    @Test
    fun navigationSurvivesCollectorGapAndIsConsumedOnce() = runTest {
        model.onIntent(SharedIntent.OpenForm)
        assertEquals(SharedEffect.NavigateToForm, model.effects.first())
        assertNull(withTimeoutOrNull(100) { model.effects.first() })
    }
}
