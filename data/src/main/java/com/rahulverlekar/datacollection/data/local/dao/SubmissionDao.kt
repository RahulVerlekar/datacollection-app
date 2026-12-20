package com.rahulverlekar.datacollection.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.rahulverlekar.datacollection.data.local.entity.SubmissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface SubmissionDao {
    @Query("SELECT COUNT(*) FROM submissions WHERE syncStatus = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    @Insert
    suspend fun insert(row: SubmissionEntity)

    @Query("""
        SELECT * FROM submissions
        WHERE createdAt >= :start AND createdAt < :endExclusive
        ORDER BY createdAt DESC, rowid DESC
    """)
    fun observe(start: Long, endExclusive: Long): Flow<List<SubmissionEntity>>

    @Query("SELECT id FROM submissions WHERE syncStatus = 'PENDING' ORDER BY createdAt, rowid")
    suspend fun pendingIds(): List<String>

    @Query("SELECT * FROM submissions WHERE id = :id AND syncStatus = 'PENDING'")
    suspend fun pending(id: String): SubmissionEntity?

    @Query("""
        UPDATE submissions SET syncStatus = 'SYNCING', syncAttempts = syncAttempts + 1,
            lastSyncAttemptAt = :at, syncError = NULL
        WHERE id = :id AND syncStatus IN ('PENDING', 'SYNCING')
    """)
    suspend fun beginAttempt(id: String, at: Long): Int

    @Query("UPDATE submissions SET syncStatus = 'SYNCED', syncedAt = :at, syncError = NULL WHERE id = :id")
    suspend fun complete(id: String, at: Long)

    @Query("UPDATE submissions SET syncStatus = 'PENDING', syncError = :message WHERE id = :id AND syncStatus != 'SYNCED'")
    suspend fun fail(id: String, message: String)

    @Query("UPDATE submissions SET syncStatus = 'PENDING', syncError = 'Upload interrupted' WHERE syncStatus = 'SYNCING'")
    suspend fun recoverInterrupted()
}
