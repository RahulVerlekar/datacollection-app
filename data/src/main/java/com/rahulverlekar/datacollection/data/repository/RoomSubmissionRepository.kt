package com.rahulverlekar.datacollection.data.repository

import android.content.Context
import android.net.Uri
import com.rahulverlekar.datacollection.data.local.dao.SubmissionDao
import com.rahulverlekar.datacollection.data.mapper.toDomain
import com.rahulverlekar.datacollection.data.mapper.toEntity
import com.rahulverlekar.datacollection.data.storage.PhotoStorage
import com.rahulverlekar.datacollection.data.sync.SyncStore
import com.rahulverlekar.datacollection.domain.model.Submission
import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomSubmissionRepository internal constructor(
    private val dao: SubmissionDao,
    private val context: Context,
    private val io: CoroutineDispatcher
) : SubmissionRepository, SyncStore {
    private val photos = PhotoStorage(context)

    override suspend fun pendingIds() = dao.pendingIds()
    override suspend fun pending(id: String) = dao.pending(id)?.toDomain()
    override suspend fun recoverInterrupted() = dao.recoverInterrupted()
    override suspend fun beginAttempt(id: String, at: Long) {
        check(dao.beginAttempt(id, at) == 1)
    }
    override suspend fun complete(id: String, at: Long) = dao.complete(id, at)
    override suspend fun fail(id: String, message: String) = dao.fail(id, message)

    override fun observePendingCount() = dao.observePendingCount()

    override fun observe(start: Long, endExclusive: Long) =
        dao.observe(start, endExclusive).map { rows -> rows.map { it.toDomain() } }

    override suspend fun insert(submission: Submission, captureUri: String?) = withContext(io) {
        val uri = captureUri?.let(Uri::parse)
        val file = uri?.let(photos::save)
        val row = if (file == null) submission else submission.copy(
            photoPath = file.relativeTo(context.filesDir).path
        )
        // Finish the insert or clean up the file even if the screen closes.
        withContext(NonCancellable) {
            try {
                dao.insert(row.toEntity())
            } catch (failure: Exception) {
                file?.delete()
                throw failure
            }
            if (uri != null && uri.authority == context.packageName + ".photos") {
                // Cache cleanup must never turn a committed save into a failed one.
                runCatching { context.contentResolver.delete(uri, null, null) }
            }
            Unit
        }
    }
}
