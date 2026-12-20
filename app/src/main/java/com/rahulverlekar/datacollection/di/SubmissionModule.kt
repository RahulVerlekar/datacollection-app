package com.rahulverlekar.datacollection.di

import android.content.Context
import com.rahulverlekar.datacollection.BuildConfig
import com.rahulverlekar.datacollection.data.connectivity.AndroidConnectivityObserver
import com.rahulverlekar.datacollection.data.network.LocalDemoApi
import com.rahulverlekar.datacollection.data.network.NetworkApi
import com.rahulverlekar.datacollection.data.network.WebhookApi
import com.rahulverlekar.datacollection.data.repository.RoomSubmissionRepository
import com.rahulverlekar.datacollection.data.submissionRepository
import com.rahulverlekar.datacollection.data.sync.DataManager
import com.rahulverlekar.datacollection.domain.connectivity.ConnectivityObserver
import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import com.rahulverlekar.datacollection.domain.usecase.ObservePendingCountUseCase
import com.rahulverlekar.datacollection.domain.usecase.SaveSubmissionUseCase
import com.rahulverlekar.datacollection.sync.SyncCoordinator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

@Module
@InstallIn(SingletonComponent::class)
object SubmissionModule {
    @Provides
    @Singleton
    fun connectivity(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope
    ): AndroidConnectivityObserver = AndroidConnectivityObserver(context, scope)

    @Provides
    fun pendingCount(repository: SubmissionRepository) = ObservePendingCountUseCase(repository)

    @Provides
    @Singleton
    fun roomRepository(
        @ApplicationContext context: Context,
        @IoDispatcher io: CoroutineDispatcher
    ): RoomSubmissionRepository = submissionRepository(context, io)

    @Provides
    fun repository(room: RoomSubmissionRepository): SubmissionRepository = room

    @Provides
    fun observer(observer: AndroidConnectivityObserver): ConnectivityObserver = observer

    @Provides
    @Singleton
    fun networkApi(@ApplicationContext context: Context): NetworkApi =
        if (BuildConfig.WEBHOOK_URL.isBlank()) LocalDemoApi
        else WebhookApi(BuildConfig.WEBHOOK_URL, context.filesDir)

    @Provides
    @Singleton
    fun dataManager(
        api: NetworkApi,
        repository: RoomSubmissionRepository,
        connectivity: AndroidConnectivityObserver
    ) = DataManager(repository, api, connectivity::isOnline)

    @Provides
    fun saveSubmission(repository: SubmissionRepository, sync: SyncCoordinator) =
        SaveSubmissionUseCase(repository) { id -> sync.schedule(id, automatic = true) }
}
