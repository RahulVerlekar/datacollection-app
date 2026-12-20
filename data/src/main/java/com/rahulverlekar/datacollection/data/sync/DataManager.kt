package com.rahulverlekar.datacollection.data.sync

import com.rahulverlekar.datacollection.data.network.NetworkApi
import com.rahulverlekar.datacollection.domain.model.Submission
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InterruptedIOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class DataManager(
    private val store: SyncStore,
    private val api: NetworkApi,
    private val online: () -> Boolean
) {
    private val lock = Mutex()

    suspend fun pendingIds() = store.pendingIds()

    // WorkManager serializes requests. A restarted worker can reclaim an interrupted row.
    suspend fun sync(ids: List<String>, progress: suspend (Int, Int) -> Unit): SyncResult = lock.withLock {
        store.recoverInterrupted()
        var synced = 0
        var failed = 0
        var interrupted = false
        progress(0, ids.size)
        for ((index, id) in ids.withIndex()) {
            if (!online()) {
                interrupted = true
                break
            }
            val entry = store.pending(id)
            if (entry != null) {
                try {
                    if (upload(entry)) synced++ else failed++
                } catch (cancelled: CancellationException) {
                    withContext(NonCancellable) { store.fail(id, "Upload interrupted") }
                    throw cancelled
                } catch (failure: Exception) {
                    store.fail(id, "Upload interrupted")
                    throw failure
                }
            }
            progress(index + 1, ids.size)
            if (!online() && (index < ids.lastIndex || failed > 0)) {
                interrupted = true
                break
            }
        }
        SyncResult(synced, failed, interrupted)
    }

    private suspend fun upload(entry: Submission): Boolean {
        val id = entry.id
        repeat(2) { attempt ->
            if (!online()) {
                store.fail(id, "Connection lost")
                return false
            }
            store.beginAttempt(id, System.currentTimeMillis())
            val response = try {
                api.submit(entry)
            } catch (_: FileNotFoundException) {
                store.fail(id, "Photo is missing")
                return false
            } catch (error: IOException) {
                val timeout = error is InterruptedIOException
                if (timeout && attempt == 0 && online()) return@repeat
                store.fail(id, when {
                    !online() -> "Connection lost"
                    timeout -> "Upload timed out"
                    else -> "Network request failed"
                })
                return false
            }
            if (response.code in 200..299 && response.acknowledgedId == id) {
                store.complete(id, System.currentTimeMillis())
                return true
            }
            if (response.code in 500..599 && attempt == 0 && online()) return@repeat
            val error = if (response.code in 200..299) "Invalid acknowledgement" else "HTTP ${response.code}"
            store.fail(id, error)
            return false
        }
        return false
    }
}
