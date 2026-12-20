package com.rahulverlekar.datacollection.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.rahulverlekar.datacollection.domain.Outcome
import com.rahulverlekar.datacollection.domain.Submission
import com.rahulverlekar.datacollection.domain.SyncStatus
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "submissions", indices = [Index(value = ["createdAt"]), Index(value = ["localId"], unique = true)])
internal data class SubmissionEntity(
    @PrimaryKey val id: String,
    val localId: String?,
    val shopName: String,
    val outcome: Outcome,
    val note: String?,
    val photoPath: String?,
    val createdAt: Long,
    val syncStatus: SyncStatus,
    val syncAttempts: Int,
    val lastSyncAttemptAt: Long?,
    val syncError: String?,
    val syncedAt: Long?
)

internal fun SubmissionEntity.toDomain() = Submission(
    id, localId, shopName, outcome, note, photoPath, createdAt,
    syncStatus, syncAttempts, lastSyncAttemptAt, syncError, syncedAt
)

internal fun Submission.toEntity() = SubmissionEntity(
    id, localId, shopName, outcome, note, photoPath, createdAt,
    syncStatus, syncAttempts, lastSyncAttemptAt, syncError, syncedAt
)

@Dao
internal interface SubmissionDao {
    @Insert
    suspend fun insert(row: SubmissionEntity)

    @Query("""
        SELECT * FROM submissions
        WHERE createdAt >= :start AND createdAt < :endExclusive
        ORDER BY createdAt DESC, rowid DESC
    """)
    fun observe(start: Long, endExclusive: Long): Flow<List<SubmissionEntity>>
}

// Room's built-in enum converters persist names as TEXT.
@Database(entities = [SubmissionEntity::class], version = 1, exportSchema = true)
internal abstract class SubmissionDatabase : RoomDatabase() {
    abstract fun submissions(): SubmissionDao
}
