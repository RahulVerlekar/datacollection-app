package com.rahulverlekar.datacollection.presentation

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SharedViewModelTest {
    private val model = SharedViewModel()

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
