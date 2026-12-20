package com.rahulverlekar.datacollection.domain.model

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
