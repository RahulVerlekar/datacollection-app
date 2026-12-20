package com.rahulverlekar.datacollection.presentation

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.*
import org.junit.Test

class SubmissionFormViewModelTest {
    private val store = InMemorySubmissions()
    private val form = SubmissionFormViewModel(store, SavedStateHandle())

    @Test
    fun blankShopIsRejected() {
        form.onIntent(FormIntent.Shop("  "))
        form.onIntent(FormIntent.SelectOutcome(Outcome.Closed))
        form.onIntent(FormIntent.Save)
        assertTrue(store.items.value.isEmpty())
    }

    @Test
    fun saveOnceWithReplacementPhoto() {
        form.onIntent(FormIntent.Shop(" Market "))
        form.onIntent(FormIntent.SelectOutcome(Outcome.Closed))
        form.onIntent(FormIntent.Note(" Call Monday "))
        form.onIntent(FormIntent.Photo("first"))
        form.onIntent(FormIntent.Photo("second"))
        repeat(2) { form.onIntent(FormIntent.Save) }
        val entry = store.items.value.single()
        assertEquals("Market", entry.shop)
        assertEquals(Outcome.Closed, entry.outcome)
        assertEquals("Call Monday", entry.note)
        assertEquals("second", entry.photo)
    }

    @Test
    fun removedPhotoIsExcludedAndNoteIsOptional() {
        form.onIntent(FormIntent.Shop("Market"))
        form.onIntent(FormIntent.SelectOutcome(Outcome.Closed))
        form.onIntent(FormIntent.Photo("first"))
        form.onIntent(FormIntent.Photo(null))
        form.onIntent(FormIntent.Save)
        assertNull(store.items.value.single().photo)
        assertEquals("", store.items.value.single().note)
    }

    @Test
    fun outcomeMustBeSelectedExplicitly() {
        form.onIntent(FormIntent.Shop("Market"))
        form.onIntent(FormIntent.Save)
        assertTrue(store.items.value.isEmpty())
    }
}
