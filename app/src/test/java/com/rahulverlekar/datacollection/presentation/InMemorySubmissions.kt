package com.rahulverlekar.datacollection.presentation

import kotlinx.coroutines.flow.*

class InMemorySubmissions : SubmissionStore {
    private val rows = MutableStateFlow<List<SubmissionRow>>(emptyList())
    val items = rows.asStateFlow()
    override fun observe(start: Long, endExclusive: Long) = items

    override suspend fun add(row: SubmissionRow) = rows.update { listOf(row) + it }
}
