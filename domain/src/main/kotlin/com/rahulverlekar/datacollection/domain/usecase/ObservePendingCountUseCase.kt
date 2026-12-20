package com.rahulverlekar.datacollection.domain.usecase

import com.rahulverlekar.datacollection.domain.repository.SubmissionRepository
import kotlinx.coroutines.flow.distinctUntilChanged

class ObservePendingCountUseCase(private val repository: SubmissionRepository) {
    operator fun invoke() = repository.observePendingCount().distinctUntilChanged()
}
