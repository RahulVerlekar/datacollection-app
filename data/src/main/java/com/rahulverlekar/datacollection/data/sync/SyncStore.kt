package com.rahulverlekar.datacollection.data.sync

import com.rahulverlekar.datacollection.domain.model.Submission

interface SyncStore {
    suspend fun pendingIds(): List<String>
    suspend fun recoverInterrupted()
    suspend fun pending(id: String): Submission?
    suspend fun beginAttempt(id: String, at: Long)
    suspend fun complete(id: String, at: Long)
    suspend fun fail(id: String, message: String)
}
