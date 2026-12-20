package com.rahulverlekar.datacollection.presentation.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rahulverlekar.datacollection.R
import com.rahulverlekar.datacollection.presentation.Outcome
import com.rahulverlekar.datacollection.presentation.label
import com.rahulverlekar.datacollection.presentation.components.*

@Composable
fun SubmissionFormRoute(
    onBack: () -> Unit,
    onEffect: (FormEffect) -> Unit,
    model: SubmissionFormViewModel = hiltViewModel()
) {
    val state by model.state.collectAsStateWithLifecycle()
    CollectEffects(model.effects, onEffect)
    BackHandler(enabled = state.isSaving) { }
    SubmissionFormScreen(state, model::onIntent, onBack)
}

@Composable
fun SubmissionFormScreen(state: FormState, onIntent: (FormIntent) -> Unit, onBack: () -> Unit) {
    val enabled = !state.isSaving
    Column(Modifier.fillMaxSize().imePadding()) {
        AppTopBar(stringResource(R.string.new_submission), enabled, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AppTextField(
                state.shop, stringResource(R.string.shop), enabled,
                error = if (state.shopError) stringResource(R.string.shop_required) else null
            ) { onIntent(FormIntent.Shop(it)) }
            AppDropdown(
                stringResource(R.string.outcome), Outcome.entries, state.outcome,
                optionLabel = { stringResource(it.label) },
                enabled = enabled,
                error = if (state.outcomeError) stringResource(R.string.outcome_required) else null
            ) { onIntent(FormIntent.SelectOutcome(it)) }
            AppTextField(state.note, stringResource(R.string.note), enabled, multiline = true) {
                onIntent(FormIntent.Note(it))
            }
            PhotoPicker(state.photo, enabled) { onIntent(FormIntent.Photo(it)) }
        }
        AppButton(
            stringResource(if (state.isSaving) R.string.saving else R.string.save),
            state.isSaving, Modifier.padding(20.dp)
        ) { onIntent(FormIntent.Save) }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormErrorsPreview() {
    MaterialTheme { SubmissionFormScreen(FormState(shopError = true, outcomeError = true), {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun SavingPreview() {
    MaterialTheme { SubmissionFormScreen(FormState("Market", Outcome.Closed, isSaving = true), {}, {}) }
}
