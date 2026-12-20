package com.rahulverlekar.datacollection.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahulverlekar.datacollection.domain.connectivity.ConnectivityObserver
import com.rahulverlekar.datacollection.domain.connectivity.NetworkStatus
import com.rahulverlekar.datacollection.domain.usecase.ObservePendingCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
class SharedViewModel @Inject constructor(
    connectivity: ConnectivityObserver,
    pendingCount: ObservePendingCountUseCase
) : ViewModel() {
    private val mutableState = MutableStateFlow(SharedState())
    val state = mutableState.asStateFlow()
    private val effectChannel = Channel<SharedEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            connectivity.observe().distinctUntilChanged().collectLatest { status ->
                // Publish the initial reading immediately. Ignore brief network handovers.
                if (state.value.network != NetworkStatus.UNKNOWN) delay(2_000)
                mutableState.update { it.withNetwork(status) }
            }
        }
        viewModelScope.launch {
            pendingCount().collect { count ->
                mutableState.update {
                    it.copy(
                        pendingCount = count,
                        prompt = if (count == 0 && it.prompt == SyncPrompt.Visible) SyncPrompt.Hidden else it.prompt
                    )
                }
            }
        }
    }

    private fun SharedState.withNetwork(next: NetworkStatus): SharedState {
        if (next == network) return this
        val restored = network == NetworkStatus.OFFLINE && next == NetworkStatus.ONLINE
        return copy(
            network = next,
            prompt = when {
                restored && pendingCount != 0 -> SyncPrompt.Visible
                restored -> SyncPrompt.Hidden
                prompt == SyncPrompt.Deferred -> SyncPrompt.Deferred
                else -> SyncPrompt.Hidden
            }
        )
    }

    fun onIntent(intent: SharedIntent) {
        when (intent) {
            is SharedIntent.ShowMessage -> mutableState.update { it.copy(message = intent.text) }
            is SharedIntent.MessageDismissed -> mutableState.update {
                if (it.message == intent.text) it.copy(message = null) else it
            }
            SharedIntent.OpenForm -> effectChannel.trySend(SharedEffect.NavigateToForm)
            SharedIntent.ShowPending -> mutableState.update {
                if ((it.pendingCount ?: 0) > 0) it.copy(prompt = SyncPrompt.Visible) else it
            }
            SharedIntent.Later -> mutableState.update { it.copy(prompt = SyncPrompt.Deferred) }
            SharedIntent.OnlineUploadSucceeded -> mutableState.update {
                if (it.network == NetworkStatus.ONLINE && it.prompt != SyncPrompt.Deferred &&
                    (it.pendingCount ?: 0) > 0
                ) it.copy(prompt = SyncPrompt.Visible) else it
            }
            is SharedIntent.Retry -> if (state.value.network == NetworkStatus.ONLINE) {
                effectChannel.trySend(SharedEffect.Retry(intent.id))
            }
            SharedIntent.SyncNow -> {
                if (state.value.network != NetworkStatus.ONLINE || !state.value.showConfirmation) return
                mutableState.update { it.copy(prompt = SyncPrompt.Hidden) }
                effectChannel.trySend(SharedEffect.RequestBatchSync)
            }
        }
    }
}
