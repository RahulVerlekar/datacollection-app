package com.rahulverlekar.datacollection.data.sync

import com.rahulverlekar.datacollection.data.network.LocalDemoApi
import com.rahulverlekar.datacollection.data.network.NetworkApi
import com.rahulverlekar.datacollection.data.network.UploadResponse
import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.Submission
import com.rahulverlekar.datacollection.domain.model.SyncStatus
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class DataManagerTest {
    private val rows = listOf("one", "two", "three").associateWith {
        Submission(it, null, "Test", Outcome.Closed, null, null, 42)
    }.toMutableMap()
    private var online = true
    private val store = object : SyncStore {
        override suspend fun pendingIds() = rows.keys.toList()
        override suspend fun recoverInterrupted() {
            rows.values.filter { it.syncStatus == SyncStatus.SYNCING }.forEach { fail(it.id, "Interrupted") }
        }
        override suspend fun pending(id: String) = rows[id]?.takeIf { it.syncStatus == SyncStatus.PENDING }
        override suspend fun beginAttempt(id: String, at: Long) {
            val row = rows.getValue(id)
            rows[id] = row.copy(syncStatus = SyncStatus.SYNCING, syncAttempts = row.syncAttempts + 1)
        }
        override suspend fun complete(id: String, at: Long) {
            rows[id] = rows.getValue(id).copy(syncStatus = SyncStatus.SYNCED, syncedAt = at, syncError = null)
        }
        override suspend fun fail(id: String, message: String) {
            rows[id] = rows.getValue(id).copy(syncStatus = SyncStatus.PENDING, syncError = message)
        }
    }
    private fun manager(api: NetworkApi) = DataManager(store, api) { online }

    @Test fun demoWaitsForConnectivityThenAcknowledgesLocally() = runTest {
        val sync = manager(LocalDemoApi)
        online = false
        assertTrue(sync.sync(listOf("one")) { _, _ -> }.interrupted)
        assertEquals(0, rows.getValue("one").syncAttempts)
        online = true
        assertEquals(SyncResult(1, 0, false), sync.sync(listOf("one")) { _, _ -> })
        assertEquals(SyncStatus.SYNCED, rows.getValue("one").syncStatus)
        assertEquals(1, rows.getValue("one").syncAttempts)
    }

    @Test fun timeoutRetriesOnceAndSyncedRowsAreSkipped() = runTest {
        var calls = 0
        val sync = manager {
            if (++calls == 1) throw SocketTimeoutException()
            UploadResponse(200, it.id)
        }
        repeat(2) { sync.sync(listOf("one")) { _, _ -> } }
        assertEquals(2, calls)
        assertEquals(2, rows.getValue("one").syncAttempts)
        assertNotNull(rows.getValue("one").syncedAt)
    }

    @Test fun partialBatchCountsResponsesAndPreservesFailures() = runTest {
        val progress = mutableListOf<Int>()
        val result = manager {
            when (it.id) {
                "one" -> UploadResponse(503, null)
                "two" -> UploadResponse(400, null)
                else -> UploadResponse(204, it.id)
            }
        }.sync(store.pendingIds()) { done, _ -> progress.add(done) }
        assertEquals(SyncResult(1, 2, false), result)
        assertEquals(listOf(0, 1, 2, 3), progress)
        assertEquals(listOf(2, 1, 1), rows.values.map { it.syncAttempts })
        assertEquals("HTTP 503", rows.getValue("one").syncError)
        assertEquals(SyncStatus.PENDING, rows.getValue("two").syncStatus)
        assertEquals(SyncStatus.SYNCED, rows.getValue("three").syncStatus)
    }

    @Test fun connectionLossLeavesRemainingRowsUntouched() = runTest {
        val result = manager {
            online = false
            throw SocketTimeoutException()
        }.sync(store.pendingIds()) { _, _ -> }
        assertTrue(result.interrupted)
        assertEquals(listOf(1, 0, 0), rows.values.map { it.syncAttempts })
        assertTrue(rows.values.all { it.syncStatus == SyncStatus.PENDING })
    }

    @Test fun cancellationReleasesCurrentRow() = runTest {
        try {
            manager { throw CancellationException() }.sync(listOf("one")) { _, _ -> }
            fail("Cancellation must propagate")
        } catch (_: CancellationException) {
            assertEquals(SyncStatus.PENDING, rows.getValue("one").syncStatus)
        }
    }

    @Test fun wrongIdIsNotAcknowledged() = runTest {
        manager { UploadResponse(200, "other") }.sync(listOf("one")) { _, _ -> }
        assertEquals(SyncStatus.PENDING, rows.getValue("one").syncStatus)
        assertEquals(1, rows.getValue("one").syncAttempts)
    }
}
