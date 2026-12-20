package com.rahulverlekar.datacollection.domain.usecase

import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.Submission
import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import java.util.UUID

class SaveSubmissionUseCase(
    private val repository: SubmissionRepository,
    private val onSaved: (String) -> Unit = {}
) {
    suspend operator fun invoke(shop: String, outcome: Outcome, note: String, photo: String?, time: Long) {
        require(shop.isNotBlank())
        val submission = Submission(
            id = UUID.randomUUID().toString(),
            localId = UUID.randomUUID().toString(),
            shopName = shop.trim(),
            outcome = outcome,
            note = note.trim().ifEmpty { null },
            photoPath = null,
            createdAt = time
        )
        repository.insert(submission, photo)
        onSaved(submission.id)
    }
}
