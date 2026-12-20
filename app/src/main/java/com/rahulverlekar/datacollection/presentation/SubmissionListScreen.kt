package com.rahulverlekar.datacollection.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import coil.compose.AsyncImage
import com.rahulverlekar.datacollection.R
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay

@Composable
fun SubmissionListScreen(model: SubmissionListViewModel = hiltViewModel(), onAdd: () -> Unit) {
    val rows by model.items.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LifecycleResumeEffect(Unit) {
        now = System.currentTimeMillis()
        onPauseOrDispose { }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            now = System.currentTimeMillis()
        }
    }
    val today = startOfDay(now)
    val entries = rows.filter { startOfDay(it.time) == today }
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(28.dp))
            Text(DateFormat.getDateInstance(DateFormat.FULL).format(Date(now)), color = colors.primary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.submissions), Modifier.weight(1f), style = type.headlineMedium)
                Text(entries.size.toString(), Modifier.background(colors.primaryContainer, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 4.dp), color = colors.onPrimaryContainer)
            }
            if (entries.isEmpty()) {
                Column(Modifier.fillMaxWidth().weight(1f), Arrangement.Center, Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.empty_title), style = type.titleLarge)
                    Text(stringResource(R.string.empty_hint), color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(96.dp))
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(entries) { row -> SubmissionCard(row) }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onAdd,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            icon = { Icon(Icons.Default.Add, null) },
            text = { Text(stringResource(R.string.new_submission)) }
        )
    }
}

@Composable
private fun SubmissionCard(row: SubmissionRow) {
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
                Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(row.time)),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
