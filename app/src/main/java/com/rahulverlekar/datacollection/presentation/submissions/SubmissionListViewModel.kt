package com.rahulverlekar.datacollection.presentation.submissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import com.rahulverlekar.datacollection.presentation.components.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
class SubmissionListViewModel @Inject constructor(
    private val repository: SubmissionRepository
) : ViewModel() {
    private val current = MutableStateFlow(ListState())
    val state = current.asStateFlow()
    private val events = Channel<ListEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    private var observation: Job? = null
    private var observedDay: Long? = null

    init { observe() }

    fun onIntent(intent: ListIntent) {
        when (intent) {
            ListIntent.Add -> events.trySend(ListEffect.OpenForm)
            ListIntent.Retry -> observe()
            ListIntent.RefreshDate -> if (observedDay != startOfDay(System.currentTimeMillis())) observe()
        }
    }

    private fun observe() {
        observation?.cancel()
        val now = System.currentTimeMillis()
        val start = startOfDay(now)
        val end = Calendar.getInstance().apply {
            timeInMillis = start
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis
        observedDay = start
        current.value = ListState(now)
        observation = viewModelScope.launch {
            repository.observe(start, end)
                .map { entries -> entries.map { it.toRow() } }
                .catch { current.value = ListState(now, UiState.Error) }
                .collect { current.value = ListState(now, UiState.Success(it)) }
        }
    }
}

fun startOfDay(now: Long): Long = Calendar.getInstance().apply {
    timeInMillis = now
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis
