package com.rahulverlekar.datacollection.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.rahulverlekar.datacollection.R
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

// Temporary UI model until Room is introduced.
enum class Outcome(val label: Int) {
    Successful(R.string.successful),
    FollowUp(R.string.follow_up),
    Closed(R.string.closed),
    Unavailable(R.string.unavailable),
    Declined(R.string.declined)
}

data class SubmissionRow(
    val shop: String,
    val outcome: Outcome,
    val note: String,
    val photo: String?,
    val time: Long
)

@Singleton
class InMemorySubmissions @Inject constructor() {
    private val rows = MutableStateFlow<List<SubmissionRow>>(emptyList())
    val items = rows.asStateFlow()

    fun add(row: SubmissionRow) = rows.update { listOf(row) + it }
}

@HiltViewModel
class SubmissionListViewModel @Inject constructor(store: InMemorySubmissions) : ViewModel() {
    val items = store.items
}

fun startOfDay(now: Long): Long = Calendar.getInstance().apply {
    timeInMillis = now
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

sealed interface FormIntent {
    data class Shop(val value: String) : FormIntent
    data class SelectOutcome(val value: Outcome) : FormIntent
    data class Note(val value: String) : FormIntent
    data class Photo(val uri: String?) : FormIntent
    data object Save : FormIntent
}

enum class FormEffect { Saved }

@HiltViewModel
class SubmissionFormViewModel @Inject constructor(
    private val store: InMemorySubmissions,
    private val saved: SavedStateHandle
) : ViewModel() {
    val shop = saved.getStateFlow("shop", "")
    val outcome = saved.getStateFlow<Outcome?>("outcome", null)
    val note = saved.getStateFlow("note", "")
    val photo = saved.getStateFlow<String?>("photo", null)
    private val events = Channel<FormEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    private var submitted = false

    fun onIntent(intent: FormIntent) {
        when (intent) {
            is FormIntent.Shop -> saved["shop"] = intent.value
            is FormIntent.SelectOutcome -> saved["outcome"] = intent.value
            is FormIntent.Note -> saved["note"] = intent.value
            is FormIntent.Photo -> saved["photo"] = intent.uri
            FormIntent.Save -> {
                val selected = outcome.value ?: return
                if (submitted || shop.value.isBlank()) return
                submitted = true
                store.add(SubmissionRow(shop.value.trim(), selected, note.value.trim(), photo.value, System.currentTimeMillis()))
                events.trySend(FormEffect.Saved)
            }
        }
    }
}
