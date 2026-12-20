package com.rahulverlekar.datacollection.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class SubmissionSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun coordinator(): SyncCoordinator
    }

    override suspend fun doWork(): Result {
        val dependencies = EntryPointAccessors.fromApplication(applicationContext, Dependencies::class.java)
        dependencies.coordinator().execute(
            id, inputData.getString("submission"), inputData.getBoolean("automatic", false)
        )
        // API failures remain pending in Room. Do not retry the chain or cancel later saves.
        return Result.success()
    }
}
