package com.rahulverlekar.datacollection.presentation

import androidx.lifecycle.SavedStateHandle
import com.rahulverlekar.datacollection.presentation.form.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Before
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SubmissionFormViewModelTest {
    @Before fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun tearDown() { Dispatchers.resetMain() }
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
