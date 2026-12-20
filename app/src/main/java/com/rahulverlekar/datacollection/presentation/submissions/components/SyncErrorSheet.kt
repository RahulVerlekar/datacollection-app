package com.rahulverlekar.datacollection.presentation.submissions.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rahulverlekar.datacollection.R
import com.rahulverlekar.datacollection.presentation.submissions.SubmissionRow
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncErrorSheet(row: SubmissionRow, online: Boolean, onClose: () -> Unit, onRetry: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose) {
        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(row.shop, style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.sync_error_title), color = MaterialTheme.colorScheme.error)
            Text(row.error.orEmpty())
            Text(stringResource(R.string.sync_attempts, row.attempts))
            row.lastAttempt?.let {
                Text(stringResource(R.string.sync_last_attempt, DateFormat.getDateTimeInstance().format(Date(it))))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onClose) { Text(stringResource(R.string.close)) }
                Button(onClick = onRetry, enabled = online) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}
