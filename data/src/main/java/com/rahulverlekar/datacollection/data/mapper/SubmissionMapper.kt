package com.rahulverlekar.datacollection.data.mapper

import com.rahulverlekar.datacollection.data.local.entity.SubmissionEntity
import com.rahulverlekar.datacollection.domain.model.Submission

internal fun SubmissionEntity.toDomain() = Submission(
    id, localId, shopName, outcome, note, photoPath, createdAt,
    syncStatus, syncAttempts, lastSyncAttemptAt, syncError, syncedAt
)

internal fun Submission.toEntity() = SubmissionEntity(
    id, localId, shopName, outcome, note, photoPath, createdAt,
    syncStatus, syncAttempts, lastSyncAttemptAt, syncError, syncedAt
)
