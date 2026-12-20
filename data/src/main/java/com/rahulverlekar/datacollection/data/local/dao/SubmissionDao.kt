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
}
