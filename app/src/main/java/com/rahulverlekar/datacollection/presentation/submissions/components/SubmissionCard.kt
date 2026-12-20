package com.rahulverlekar.datacollection.presentation.submissions.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.rahulverlekar.datacollection.R
import java.text.DateFormat
import java.util.Date
import com.rahulverlekar.datacollection.domain.SyncStatus

import androidx.compose.ui.tooling.preview.Preview
import com.rahulverlekar.datacollection.presentation.Outcome
import com.rahulverlekar.datacollection.presentation.label
import com.rahulverlekar.datacollection.presentation.SubmissionRow

@Composable
fun SubmissionCard(row: SubmissionRow) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            row.photo?.let {
                AsyncImage(it, stringResource(R.string.photo), Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(row.shop, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(row.outcome.label), color = MaterialTheme.colorScheme.primary)
                if (row.note.isNotEmpty()) Text(row.note, maxLines = 3, overflow = TextOverflow.Ellipsis)
                val status = when (row.status) {
                    SyncStatus.PENDING -> R.string.pending
                    SyncStatus.SYNCING -> R.string.syncing
                    SyncStatus.SYNCED -> R.string.synced
                }
                Text(stringResource(status), style = MaterialTheme.typography.labelMedium)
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
