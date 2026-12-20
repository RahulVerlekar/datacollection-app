package com.rahulverlekar.datacollection.presentation.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahulverlekar.datacollection.presentation.SubmissionRow
import com.rahulverlekar.datacollection.presentation.SubmissionStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SubmissionFormViewModel @Inject constructor(
    private val store: SubmissionStore,
    private val saved: SavedStateHandle
) : ViewModel() {
    private val current = MutableStateFlow(
        FormState(saved["shop"] ?: "", saved["outcome"], saved["note"] ?: "", saved["photo"])
    )
    val state = current.asStateFlow()
    private val events = Channel<FormEffect>(Channel.BUFFERED)
    val effects = events.receiveAsFlow()
    private var submitted = false

    fun onIntent(intent: FormIntent) {
        val draft = current.value
        if (submitted || draft.isSaving) return
        val next = when (intent) {
            is FormIntent.Shop -> draft.copy(shop = intent.value, shopError = false)
            is FormIntent.SelectOutcome -> draft.copy(outcome = intent.value, outcomeError = false)
            is FormIntent.Note -> draft.copy(note = intent.value)
            is FormIntent.Photo -> draft.copy(photo = intent.uri)
            FormIntent.Save -> return save(draft)
        }
        current.value = next
        saved["shop"] = next.shop
        saved["outcome"] = next.outcome
        saved["note"] = next.note
        saved["photo"] = next.photo
    }

    private fun save(draft: FormState) {
        if (draft.shop.isBlank() || draft.outcome == null) {
            current.value = draft.copy(shopError = draft.shop.isBlank(), outcomeError = draft.outcome == null)
            return
        }
        current.value = draft.copy(isSaving = true)
        viewModelScope.launch {
            try {
                store.add(SubmissionRow(
                    draft.shop.trim(), draft.outcome, draft.note.trim(), draft.photo, System.currentTimeMillis()
                ))
                submitted = true
                events.send(FormEffect.Saved)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                events.send(FormEffect.SaveFailed)
            } finally {
                current.value = draft
            }
        }
    }
}
