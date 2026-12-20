package com.rahulverlekar.datacollection.presentation.submissions.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulverlekar.datacollection.R

@Composable
fun SyncConfirmationBanner(count: Int, online: Boolean, onLater: () -> Unit, onSync: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(pluralStringResource(R.plurals.pending_count, count, count),
                style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onLater) { Text(stringResource(R.string.later)) }
                Button(onClick = onSync, enabled = online) { Text(stringResource(R.string.sync_now)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmationPreview() {
    MaterialTheme { SyncConfirmationBanner(5, true, {}, {}) }
}
