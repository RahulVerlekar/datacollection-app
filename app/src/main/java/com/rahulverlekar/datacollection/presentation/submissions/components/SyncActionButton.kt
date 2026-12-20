package com.rahulverlekar.datacollection.presentation.submissions.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulverlekar.datacollection.R

@Composable
fun SyncActionButton(count: Int, onClick: () -> Unit) {
    if (count <= 0) return
    IconButton(onClick = onClick, modifier = Modifier.padding(start = 8.dp)) {
        BadgedBox(badge = {
            Badge(Modifier.clearAndSetSemantics {}) { Text(if (count > 99) "99+" else count.toString()) }
        }) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = pluralStringResource(R.plurals.pending_count, count, count),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActionPreview() {
    MaterialTheme { SyncActionButton(5) {} }
}
