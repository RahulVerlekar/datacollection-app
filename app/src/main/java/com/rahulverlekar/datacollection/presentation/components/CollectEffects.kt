package com.rahulverlekar.datacollection.presentation.components

import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

@Composable
fun <T> CollectEffects(effects: Flow<T>, onEffect: (T) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latest by rememberUpdatedState(onEffect)
    LaunchedEffect(lifecycle, effects) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            effects.collect { latest(it) }
        }
    }
}
