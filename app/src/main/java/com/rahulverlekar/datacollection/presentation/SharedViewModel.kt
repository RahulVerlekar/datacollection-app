package com.rahulverlekar.datacollection.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

data class SharedState(val message: String? = null)

sealed interface SharedIntent {
    data class ShowMessage(val text: String) : SharedIntent
    data class MessageDismissed(val text: String) : SharedIntent
    data object OpenForm : SharedIntent
}

sealed interface SharedEffect {
    data object NavigateToForm : SharedEffect
}

@HiltViewModel
class SharedViewModel @Inject constructor() : ViewModel() {
    private val mutableState = MutableStateFlow(SharedState())
    val state = mutableState.asStateFlow()

    private val effectChannel = Channel<SharedEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    fun onIntent(intent: SharedIntent) {
        when (intent) {
            is SharedIntent.ShowMessage -> mutableState.value = SharedState(intent.text)
            is SharedIntent.MessageDismissed -> mutableState.update {
                if (it.message == intent.text) it.copy(message = null) else it
            }
            SharedIntent.OpenForm -> effectChannel.trySend(SharedEffect.NavigateToForm)
        }
    }
}
