package com.rahulverlekar.datacollection.presentation.submissions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.rahulverlekar.datacollection.R
import com.rahulverlekar.datacollection.domain.connectivity.NetworkStatus
import com.rahulverlekar.datacollection.presentation.SharedIntent
import com.rahulverlekar.datacollection.presentation.SharedState
import com.rahulverlekar.datacollection.presentation.components.*
import com.rahulverlekar.datacollection.presentation.submissions.components.*
import kotlinx.coroutines.delay

@Composable
fun SubmissionListRoute(
    shared: SharedState,
    onSharedIntent: (SharedIntent) -> Unit,
    model: SubmissionListViewModel = hiltViewModel(),
    onAdd: () -> Unit
) {
    val state by model.state.collectAsStateWithLifecycle()
    CollectEffects(model.effects) { if (it == ListEffect.OpenForm) onAdd() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(model, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                model.onIntent(ListIntent.RefreshDate)
                delay(60_000)
            }
        }
    }
    SubmissionListScreen(state, shared, onSharedIntent, model::onIntent)
}

@Composable
fun SubmissionListScreen(
    state: ListState,
    shared: SharedState = SharedState(),
    onSharedIntent: (SharedIntent) -> Unit = {},
    onIntent: (ListIntent) -> Unit
) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val failed = (state.entries as? UiState.Success)?.data?.find { it.id == selected && it.error != null }
    if (failed != null) {
        SyncErrorSheet(
            failed,
            online = shared.network == NetworkStatus.ONLINE,
            onClose = { selected = null },
            onRetry = {
                selected = null
                onSharedIntent(SharedIntent.Retry(failed.id))
            }
        )
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(28.dp))
            val pending = shared.pendingCount ?: 0
            SubmissionHeader(state.date, (state.entries as? UiState.Success)?.data?.size, pending) {
                onSharedIntent(SharedIntent.ShowPending)
            }
            if (shared.showConfirmation) {
                SyncConfirmationBanner(
                    count = pending,
                    online = shared.network == NetworkStatus.ONLINE,
                    onLater = { onSharedIntent(SharedIntent.Later) },
                    onSync = { onSharedIntent(SharedIntent.SyncNow) }
                )
            }
            when (val entries = state.entries) {
                UiState.Loading -> LoadingIndicator()
                UiState.Error -> ErrorState(stringResource(R.string.load_failed)) { onIntent(ListIntent.Retry) }
                is UiState.Success -> if (entries.data.isEmpty()) {
                    EmptyState(stringResource(R.string.empty_title), stringResource(R.string.empty_hint))
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(entries.data, key = { it.id }) { row ->
                            SubmissionCard(row) { selected = row.id }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { onIntent(ListIntent.Add) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            icon = { Icon(Icons.Default.Add, null) },
            text = { Text(stringResource(R.string.new_submission)) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyPreview() {
    MaterialTheme { SubmissionListScreen(ListState(entries = UiState.Success(emptyList()))) {} }
}

@Preview(showBackground = true)
@Composable
private fun LoadingPreview() {
    MaterialTheme { SubmissionListScreen(ListState()) {} }
}
