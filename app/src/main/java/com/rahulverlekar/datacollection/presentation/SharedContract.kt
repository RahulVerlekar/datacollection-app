package com.rahulverlekar.datacollection.presentation

import com.rahulverlekar.datacollection.domain.connectivity.NetworkStatus

enum class SyncPrompt { Hidden, Visible, Deferred }

data class SharedState(
    val message: String? = null,
    val network: NetworkStatus = NetworkStatus.UNKNOWN,
    val pendingCount: Int? = null,
    val prompt: SyncPrompt = SyncPrompt.Hidden
) {
    val showConfirmation: Boolean
        get() = prompt == SyncPrompt.Visible && (pendingCount ?: 0) > 0
}

sealed interface SharedIntent {
    data class ShowMessage(val text: String) : SharedIntent
    data class MessageDismissed(val text: String) : SharedIntent
    data object OpenForm : SharedIntent
    data object ShowPending : SharedIntent
    data object Later : SharedIntent
    data object SyncNow : SharedIntent
    data class Retry(val id: String) : SharedIntent
    data object OnlineUploadSucceeded : SharedIntent
}

sealed interface SharedEffect {
    data object NavigateToForm : SharedEffect
    data class Retry(val id: String) : SharedEffect
    data object RequestBatchSync : SharedEffect
}
