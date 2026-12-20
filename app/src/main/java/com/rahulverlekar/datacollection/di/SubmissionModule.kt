package com.rahulverlekar.datacollection.di

import android.content.Context
import com.rahulverlekar.datacollection.data.connectivity.AndroidConnectivityObserver
import com.rahulverlekar.datacollection.data.submissionRepository
import com.rahulverlekar.datacollection.domain.connectivity.ConnectivityObserver
import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import com.rahulverlekar.datacollection.domain.usecase.ObservePendingCountUseCase
import com.rahulverlekar.datacollection.domain.usecase.SaveSubmissionUseCase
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
    ): ConnectivityObserver = AndroidConnectivityObserver(context, scope)

    @Provides
    fun pendingCount(repository: SubmissionRepository) = ObservePendingCountUseCase(repository)

    @Provides
    @Singleton
    fun repository(
        @ApplicationContext context: Context,
        @IoDispatcher io: CoroutineDispatcher
    ): SubmissionRepository = submissionRepository(context, io)

    @Provides
    fun saveSubmission(repository: SubmissionRepository) = SaveSubmissionUseCase(repository)
}
