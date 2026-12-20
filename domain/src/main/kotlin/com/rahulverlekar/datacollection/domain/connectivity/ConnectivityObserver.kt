package com.rahulverlekar.datacollection.domain.connectivity

import kotlinx.coroutines.flow.Flow

fun interface ConnectivityObserver {
    fun observe(): Flow<NetworkStatus>
}
