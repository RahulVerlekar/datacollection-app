package com.rahulverlekar.datacollection.domain.repository

import com.rahulverlekar.datacollection.domain.model.Submission
import kotlinx.coroutines.flow.Flow

interface SubmissionRepository {
    fun observePendingCount(): Flow<Int>
    fun observe(start: Long, endExclusive: Long): Flow<List<Submission>>
    suspend fun insert(submission: Submission, captureUri: String?)
}
