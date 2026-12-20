package com.rahulverlekar.datacollection.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.rahulverlekar.datacollection.data.local.database.SubmissionDatabase
import com.rahulverlekar.datacollection.data.repository.RoomSubmissionRepository
import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.Submission
import com.rahulverlekar.datacollection.domain.model.SyncStatus
import com.rahulverlekar.datacollection.domain.usecase.SaveSubmissionUseCase
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class SubmissionPersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "test-${UUID.randomUUID()}.db"
    private fun open() = Room.databaseBuilder(context, SubmissionDatabase::class.java, name).build()
    private var db = open()
    private fun repository() = RoomSubmissionRepository(db.submissions(), context, Dispatchers.IO)

    @After fun cleanUp() {
        db.close()
        context.deleteDatabase(name)
    }

    @Test fun deviceIdsAndPhotoSurviveReopen() = runBlocking {
        val capture = File.createTempFile("test", ".png", context.cacheDir)
        val bitmap = Bitmap.createBitmap(2400, 1200, Bitmap.Config.ARGB_8888)
        capture.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        SaveSubmissionUseCase(repository())(" Shop ", Outcome.Successful, " ", Uri.fromFile(capture).toString(), 42)
        capture.delete()
        val original = repository().observe(0, 100).first().single()
        db.close()
        db = open()
        val row = repository().observe(0, 100).first().single()
        assertEquals(original, row)
        assertNotNull(row.localId)
        assertNotEquals(row.id, row.localId)
        assertEquals("Shop", row.shopName)
        assertNull(row.note)
        assertEquals(SyncStatus.PENDING, row.syncStatus)
        assertEquals(0, row.syncAttempts)
        assertNull(row.syncError)
        val relative = requireNotNull(row.photoPath)
        assertFalse(File(relative).isAbsolute)
        val file = File(context.filesDir, relative)
        try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, options)
            assertEquals("image/jpeg", options.outMimeType)
            assertEquals(1280, options.outWidth)
            assertEquals(640, options.outHeight)
        } finally {
            file.delete()
        }
        Unit
    }

    @Test fun nonLocalRowsKeepNullAndQueryUsesHalfOpenRange() = runBlocking {
        val repo = repository()
        val row = Submission("first", null, "Shop", Outcome.Closed, "Note", null, 10,
            SyncStatus.PENDING, 2, 15, "Timeout", null)
        val newer = row.copy(id = "second", createdAt = 19, syncStatus = SyncStatus.SYNCED,
            syncError = null, syncedAt = 25)
        listOf(row, newer, row.copy(id = "past", createdAt = 9), row.copy(id = "next", createdAt = 20))
            .forEach { repo.insert(it, null) }
        assertEquals(listOf(newer, row), repo.observe(10, 20).first())
        assertEquals(3, repo.observePendingCount().first())
    }

    @Test fun corruptCaptureDoesNotSavePartialRecord() = runBlocking {
        val capture = File.createTempFile("empty", ".jpg", context.cacheDir)
        try {
            SaveSubmissionUseCase(repository())("Market", Outcome.Closed, "", Uri.fromFile(capture).toString(), 5)
            fail("Invalid capture should fail")
        } catch (_: java.io.IOException) {
            assertTrue(repository().observe(0, 10).first().isEmpty())
        } finally {
            capture.delete()
        }
    }

    @Test fun interruptedAndFailedUploadsCanResumeWithoutResendingSuccesses() = runBlocking {
        val repo = repository()
        val saved = mutableListOf<String>()
        val save = SaveSubmissionUseCase(repo) { saved.add(it) }
        save("Test", Outcome.Closed, "", null, 1)
        save("Market", Outcome.Successful, "", null, 2)
        val (first, second) = saved
        repo.beginAttempt(first, 10)
        repo.complete(first, 11)
        repo.beginAttempt(second, 12)
        db.close()
        db = open()
        val reopened = repository()
        reopened.recoverInterrupted()
        assertEquals(listOf(second), reopened.pendingIds())
        assertNull(reopened.pending(first))
        reopened.beginAttempt(second, 13)
        reopened.fail(second, "HTTP 500")
        val failed = requireNotNull(reopened.pending(second))
        assertEquals(2, failed.syncAttempts)
        assertEquals(13L, failed.lastSyncAttemptAt)
        assertEquals("HTTP 500", failed.syncError)
        reopened.beginAttempt(second, 14)
        reopened.complete(second, 15)
        val synced = reopened.observe(0, 3).first().first()
        assertEquals(3, synced.syncAttempts)
        assertNull(synced.syncError)
        assertEquals(15L, synced.syncedAt)
        assertEquals(0, reopened.observePendingCount().first())
    }
}
