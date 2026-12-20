package com.rahulverlekar.datacollection.presentation.submissions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulverlekar.datacollection.R
import java.text.DateFormat
import java.util.Date

@Composable
fun SubmissionHeader(date: Long, count: Int?, pending: Int = 0, onPending: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    Column {
        Text(DateFormat.getDateInstance(DateFormat.FULL).format(Date(date)), color = colors.primary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.submissions), Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
            if (count != null) {
                Text(count.toString(), Modifier.background(colors.primaryContainer, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 4.dp), color = colors.onPrimaryContainer)
            }
            SyncActionButton(pending, onPending)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HeaderPreview() {
    MaterialTheme { SubmissionHeader(0, 3, 5) }
}
