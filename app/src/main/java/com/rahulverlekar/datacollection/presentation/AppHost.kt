package com.rahulverlekar.datacollection.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.rahulverlekar.datacollection.domain.connectivity.NetworkStatus
import com.rahulverlekar.datacollection.presentation.components.ConnectivityBanner
import com.rahulverlekar.datacollection.presentation.form.FormEffect
import com.rahulverlekar.datacollection.presentation.form.SubmissionFormRoute
import com.rahulverlekar.datacollection.presentation.submissions.SubmissionListRoute

private const val LIST = "submissions"
private const val FORM = "form"

@Composable
fun AppHost(shared: SharedViewModel) {
    val nav = rememberNavController()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val state by shared.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    val unavailable = stringResource(R.string.sync_unavailable)
    LaunchedEffect(shared, lifecycle, nav, unavailable) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            shared.effects.collect { effect ->
                when (effect) {
                    SharedEffect.RequestBatchSync -> shared.onIntent(SharedIntent.ShowMessage(unavailable))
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

    Scaffold(snackbarHost = { SnackbarHost(snackbar, Modifier.imePadding()) }) { padding ->
        Column(Modifier.padding(padding)) {
            if (state.network == NetworkStatus.OFFLINE) ConnectivityBanner()
            NavHost(nav, startDestination = LIST, modifier = Modifier.weight(1f)) {
                composable(LIST) {
                    SubmissionListRoute(state, shared::onIntent) {
                        shared.onIntent(SharedIntent.OpenForm)
                    }
                }
                composable(FORM) {
                    val success = stringResource(R.string.saved)
                    val failure = stringResource(R.string.save_failed)
                    SubmissionFormRoute(
                        onBack = { nav.popBackStack() },
                        onEffect = { effect ->
                            when (effect) {
                                FormEffect.Saved -> {
                                    nav.popBackStack()
                                    shared.onIntent(SharedIntent.ShowMessage(success))
                                }
                                FormEffect.SaveFailed -> shared.onIntent(SharedIntent.ShowMessage(failure))
                            }
                        }
                    )
                }
            }
        }
    }
}
