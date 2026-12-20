package com.rahulverlekar.datacollection.sync

import android.content.Context
import androidx.work.*
import com.rahulverlekar.datacollection.BuildConfig
import com.rahulverlekar.datacollection.data.connectivity.AndroidConnectivityObserver
import com.rahulverlekar.datacollection.data.sync.DataManager
import com.rahulverlekar.datacollection.di.ApplicationScope
import com.rahulverlekar.datacollection.di.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*

@Singleton
class SyncCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val manager: DataManager,
    private val connectivity: AndroidConnectivityObserver,
    @ApplicationScope private val scope: CoroutineScope,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    private val updates = Channel<SyncNotice>(Channel.UNLIMITED)
    val notices = updates.receiveAsFlow()
    private val current = MutableStateFlow<UploadProgress?>(null)
    val progress = current.asStateFlow()

    fun schedule(id: String? = null, automatic: Boolean = false) {
        scope.launch(io) {
            if (!connectivity.isOnline()) {
                if (!automatic) updates.send(SyncNotice.Offline)
                return@launch
            }
            if (BuildConfig.WEBHOOK_URL.isBlank()) {
                updates.send(SyncNotice.Unconfigured)
                return@launch
            }
            val requestId = UUID.randomUUID()
            try {
                if (id == null) {
                    // Snapshot membership outside WorkManager's 10 KB input limit.
                    val ids = manager.pendingIds()
                    if (ids.isEmpty()) return@launch
                    snapshot(requestId).writeText(ids.joinToString("\n"))
                }
                val work = OneTimeWorkRequestBuilder<SubmissionSyncWorker>()
                    .setId(requestId)
                    .setInputData(workDataOf("submission" to id, "automatic" to automatic))
                    .build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    "submission-sync", ExistingWorkPolicy.APPEND_OR_REPLACE, work
                ).result.get()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (id == null) snapshot(requestId).delete()
                updates.send(SyncNotice.Failed)
            }
        }
    }

    private fun snapshot(id: UUID) = File(context.noBackupFilesDir, "sync-$id.ids")

    internal suspend fun execute(request: UUID, id: String?, automatic: Boolean) = withContext(io) {
        val batch = if (id == null) snapshot(request) else null
        try {
            if (BuildConfig.WEBHOOK_URL.isBlank()) {
                updates.send(SyncNotice.Unconfigured)
                batch?.delete()
                return@withContext
            }
            val ids = batch?.readLines() ?: listOf(requireNotNull(id))
            val result = manager.sync(ids) { done, total ->
                current.value = UploadProgress(done, if (batch == null) null else total)
            }
            if (result.interrupted || result.synced + result.failed > 0) {
                updates.send(SyncNotice.Finished(result, automatic))
            }
            batch?.delete()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            updates.send(SyncNotice.Failed)
            batch?.delete()
        } finally {
            current.value = null
        }
    }
}
