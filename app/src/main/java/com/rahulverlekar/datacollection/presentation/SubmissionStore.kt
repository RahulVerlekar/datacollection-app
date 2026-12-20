package com.rahulverlekar.datacollection.presentation

import com.rahulverlekar.datacollection.R
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.*

// Temporary UI model until Room is introduced.
enum class Outcome(val label: Int) {
    Successful(R.string.successful),
    FollowUp(R.string.follow_up),
    Closed(R.string.closed),
    Unavailable(R.string.unavailable),
    Declined(R.string.declined)
}

data class SubmissionRow(
    val shop: String,
    val outcome: Outcome,
    val note: String,
    val photo: String?,
    val time: Long
)

interface SubmissionStore {
    val items: Flow<List<SubmissionRow>>
    suspend fun add(row: SubmissionRow)
}

@Singleton
class InMemorySubmissions @Inject constructor() : SubmissionStore {
    private val rows = MutableStateFlow<List<SubmissionRow>>(emptyList())
    override val items = rows.asStateFlow()

    override suspend fun add(row: SubmissionRow) = rows.update { listOf(row) + it }
}

@Module
@InstallIn(SingletonComponent::class)
interface StoreModule {
    @Binds fun bindStore(store: InMemorySubmissions): SubmissionStore
}
