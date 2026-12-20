package com.rahulverlekar.datacollection.di

import android.content.Context
import com.rahulverlekar.datacollection.data.submissionRepository
import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import com.rahulverlekar.datacollection.domain.usecase.SaveSubmissionUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object SubmissionModule {
    @Provides
    @Singleton
    fun repository(
        @ApplicationContext context: Context,
        @IoDispatcher io: CoroutineDispatcher
    ): SubmissionRepository = submissionRepository(context, io)

    @Provides
    fun saveSubmission(repository: SubmissionRepository) = SaveSubmissionUseCase(repository)
}
