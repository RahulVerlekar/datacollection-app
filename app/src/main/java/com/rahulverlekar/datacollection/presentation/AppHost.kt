package com.rahulverlekar.datacollection.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rahulverlekar.datacollection.R

private const val LIST = "submissions"
private const val FORM = "form"

@Composable
fun AppHost(shared: SharedViewModel) {
    val nav = rememberNavController()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val state by shared.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(shared, lifecycle, nav) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            shared.effects.collect { effect ->
                when (effect) {
                    SharedEffect.NavigateToForm -> nav.navigate(FORM) { launchSingleTop = true }
                }
            }
        }
    }

    LaunchedEffect(state.message, lifecycle) {
        val message = state.message ?: return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            snackbar.showSnackbar(message)
            shared.onIntent(SharedIntent.MessageDismissed(message))
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        NavHost(nav, startDestination = LIST, modifier = Modifier.padding(padding)) {
            composable(LIST) {
                Placeholder(stringResource(R.string.submissions), stringResource(R.string.new_submission)) {
                    shared.onIntent(SharedIntent.OpenForm)
                }
            }
            composable(FORM) {
                Placeholder(stringResource(R.string.new_submission), stringResource(R.string.back)) {
                    nav.navigateUp()
                }
            }
        }
    }
}

@Composable
private fun Placeholder(title: String, action: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title)
        Button(onClick = onClick) { Text(action) }
    }
}
