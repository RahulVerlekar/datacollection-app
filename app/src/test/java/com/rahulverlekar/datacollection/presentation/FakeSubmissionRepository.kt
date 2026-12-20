package com.rahulverlekar.datacollection.presentation

import com.rahulverlekar.datacollection.domain.model.Submission
import com.rahulverlekar.datacollection.domain.model.SyncStatus
import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeSubmissionRepository : SubmissionRepository {
    override fun observePendingCount() = items.map { list -> list.count { it.syncStatus == SyncStatus.PENDING } }

    val items = MutableStateFlow<List<Submission>>(emptyList())
    var lastCapture: String? = null
        private set

    override fun observe(start: Long, endExclusive: Long) = items.map { rows ->
        rows.filter { it.createdAt in start until endExclusive }
    }

    override suspend fun insert(submission: Submission, captureUri: String?) {
        lastCapture = captureUri
        items.value = items.value + submission
    }
}
