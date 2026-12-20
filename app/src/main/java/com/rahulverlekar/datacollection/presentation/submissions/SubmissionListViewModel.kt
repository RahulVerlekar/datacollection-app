package com.rahulverlekar.datacollection.presentation.submissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahulverlekar.datacollection.presentation.SubmissionRow
import com.rahulverlekar.datacollection.presentation.SubmissionStore
import com.rahulverlekar.datacollection.presentation.components.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
class SubmissionListViewModel @Inject constructor(private val store: SubmissionStore) : ViewModel() {
    private val current = MutableStateFlow(ListState())
    val state = current.asStateFlow()
    private val events = Channel<ListEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    private var observation: Job? = null
    private var rows: List<SubmissionRow> = emptyList()

    init { observe() }

    fun onIntent(intent: ListIntent) {
        when (intent) {
            ListIntent.Add -> events.trySend(ListEffect.OpenForm)
            ListIntent.Retry -> observe()
            ListIntent.RefreshDate -> if (current.value.entries is UiState.Success) showToday()
        }
    }

    private fun observe() {
        observation?.cancel()
        current.value = ListState()
        observation = viewModelScope.launch {
            store.items.catch { current.value = ListState(entries = UiState.Error) }
                .collect {
                    rows = it
                    showToday()
                }
        }
    }

    private fun showToday() {
        val now = System.currentTimeMillis()
        val start = startOfDay(now)
        current.value = ListState(now, UiState.Success(rows.filter { it.time in start..now }))
    }
}

fun startOfDay(now: Long): Long = Calendar.getInstance().apply {
    timeInMillis = now
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis
