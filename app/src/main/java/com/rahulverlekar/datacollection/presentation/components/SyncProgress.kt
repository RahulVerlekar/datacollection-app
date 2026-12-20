package com.rahulverlekar.datacollection.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulverlekar.datacollection.R

@Composable
fun SyncProgress(completed: Int = 0, total: Int? = null) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (total == null) {
            Text(stringResource(R.string.syncing))
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else {
            require(total > 0 && completed in 0..total)
            Text(stringResource(R.string.sync_progress, completed, total))
            LinearProgressIndicator(progress = { completed.toFloat() / total }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProgressPreview() {
    MaterialTheme {
        Column {
            SyncProgress()
            SyncProgress(3, 5)
        }
    }
}
