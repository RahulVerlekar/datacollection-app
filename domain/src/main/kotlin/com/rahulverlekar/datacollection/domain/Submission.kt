package com.rahulverlekar.datacollection.domain

import kotlinx.coroutines.flow.Flow
import java.util.UUID

enum class Outcome { Successful, FollowUp, Closed, Unavailable, Declined }
enum class SyncStatus { PENDING, SYNCING, SYNCED }

data class Submission(
    val id: String,
    val localId: String?,
    val shopName: String,
    val outcome: Outcome,
    val note: String?,
    val photoPath: String?,
    val createdAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val syncAttempts: Int = 0,
    val lastSyncAttemptAt: Long? = null,
    val syncError: String? = null,
    val syncedAt: Long? = null
)

interface SubmissionRepository {
    fun observe(start: Long, endExclusive: Long): Flow<List<Submission>>
    suspend fun insert(submission: Submission, captureUri: String?)
}

class SaveSubmission(private val repository: SubmissionRepository) {
    suspend operator fun invoke(shop: String, outcome: Outcome, note: String, photo: String?, time: Long) {
        require(shop.isNotBlank())
        val submission = Submission(
            id = UUID.randomUUID().toString(),
            localId = UUID.randomUUID().toString(),
            shopName = shop.trim(),
            outcome = outcome,
            note = note.trim().ifEmpty { null },
            photoPath = null,
            createdAt = time
        )
        repository.insert(submission, photo)
    }
}
