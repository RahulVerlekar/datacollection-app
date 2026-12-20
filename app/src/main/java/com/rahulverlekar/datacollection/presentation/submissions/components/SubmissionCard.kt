package com.rahulverlekar.datacollection.presentation.submissions.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.rahulverlekar.datacollection.BuildConfig
import com.rahulverlekar.datacollection.R
import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.SyncStatus
import com.rahulverlekar.datacollection.presentation.label
import com.rahulverlekar.datacollection.presentation.submissions.SubmissionRow
import java.io.File
import java.text.DateFormat
import java.util.Date

@Composable
fun SubmissionCard(row: SubmissionRow, onFailure: () -> Unit = {}) {
    val failed = row.status == SyncStatus.PENDING && row.error != null
    val action = if (failed) Modifier.clickable(onClick = onFailure) else Modifier
    Card(Modifier.fillMaxWidth().then(action)) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            row.photoPath?.let { path ->
                AsyncImage(
                    model = File(LocalContext.current.filesDir, path),
                    contentDescription = stringResource(R.string.photo),
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(row.shop, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(row.outcome.label), color = MaterialTheme.colorScheme.primary)
                if (row.note.isNotEmpty()) Text(row.note, maxLines = 3, overflow = TextOverflow.Ellipsis)
                val status = when (row.status) {
                    SyncStatus.PENDING -> R.string.pending
                    SyncStatus.SYNCING -> R.string.syncing
                    SyncStatus.SYNCED -> if (BuildConfig.WEBHOOK_URL.isBlank()) R.string.demo_synced else R.string.synced
                }
                Text(
                    stringResource(if (failed) R.string.sync_failed_short else status),
                    color = if (failed) MaterialTheme.colorScheme.error else LocalContentColor.current,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(row.time)),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CardPreview() {
    MaterialTheme { SubmissionCard(SubmissionRow("Market", Outcome.FollowUp, "Call Monday", null, 0)) }
}
