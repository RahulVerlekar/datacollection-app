package com.rahulverlekar.datacollection.presentation.submissions

import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.Submission
import com.rahulverlekar.datacollection.domain.model.SyncStatus

data class SubmissionRow(
    val shop: String,
    val outcome: Outcome,
    val note: String,
    val photoPath: String?,
    val time: Long,
    val status: SyncStatus = SyncStatus.PENDING
)

fun Submission.toRow() = SubmissionRow(
    shop = shopName,
    outcome = outcome,
    note = note.orEmpty(),
    photoPath = photoPath,
    time = createdAt,
    status = syncStatus
)
