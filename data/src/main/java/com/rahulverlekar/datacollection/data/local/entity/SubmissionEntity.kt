package com.rahulverlekar.datacollection.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.SyncStatus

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
