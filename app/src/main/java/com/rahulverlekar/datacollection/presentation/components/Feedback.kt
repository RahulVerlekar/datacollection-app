package com.rahulverlekar.datacollection.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulverlekar.datacollection.R

@Composable
fun LoadingIndicator() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun EmptyState(title: String, hint: String) {
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(hint, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(96.dp))
    }
}

@Composable
fun ErrorState(message: String, retry: () -> Unit) {
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(message, color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = retry) { Text(stringResource(R.string.retry)) }
    }
}

@Preview(showBackground = true, heightDp = 200)
@Composable
private fun RetryPreview() {
    MaterialTheme { ErrorState(stringResource(R.string.load_failed)) {} }
}
