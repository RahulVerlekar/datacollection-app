package com.rahulverlekar.datacollection.presentation.form

import com.rahulverlekar.datacollection.presentation.Outcome

data class FormState(
    val shop: String = "",
    val outcome: Outcome? = null,
    val note: String = "",
    val photo: String? = null,
    val shopError: Boolean = false,
    val outcomeError: Boolean = false,
    val isSaving: Boolean = false
)

sealed interface FormIntent {
    data class Shop(val value: String) : FormIntent
    data class SelectOutcome(val value: Outcome) : FormIntent
    data class Note(val value: String) : FormIntent
    data class Photo(val uri: String?) : FormIntent
    data object Save : FormIntent
}

enum class FormEffect { Saved, SaveFailed }
