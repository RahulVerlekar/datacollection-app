package com.rahulverlekar.datacollection.presentation

import android.content.Context
import com.rahulverlekar.datacollection.R
import com.rahulverlekar.datacollection.data.submissionRepository
import com.rahulverlekar.datacollection.di.IoDispatcher
import com.rahulverlekar.datacollection.domain.SaveSubmission
import com.rahulverlekar.datacollection.domain.SubmissionRepository
import com.rahulverlekar.datacollection.domain.SyncStatus
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

typealias Outcome = com.rahulverlekar.datacollection.domain.Outcome

val Outcome.label: Int
    get() = when (this) {
        Outcome.Successful -> R.string.successful
        Outcome.FollowUp -> R.string.follow_up
        Outcome.Closed -> R.string.closed
        Outcome.Unavailable -> R.string.unavailable
        Outcome.Declined -> R.string.declined
    }

data class SubmissionRow(
    val shop: String,
    val outcome: Outcome,
    val note: String,
    val photo: String?,
    val time: Long,
    val status: SyncStatus = SyncStatus.PENDING
)

interface SubmissionStore {
    fun observe(start: Long, endExclusive: Long): Flow<List<SubmissionRow>>
    suspend fun add(row: SubmissionRow)
}

private class PersistentSubmissions(
    private val repository: SubmissionRepository,
    private val files: File
) : SubmissionStore {
    private val save = SaveSubmission(repository)

    override fun observe(start: Long, endExclusive: Long) =
        repository.observe(start, endExclusive).map { entries ->
            entries.map { entry ->
                SubmissionRow(
                    entry.shopName, entry.outcome, entry.note.orEmpty(),
                    entry.photoPath?.let { File(files, it).absolutePath },
                    entry.createdAt, entry.syncStatus
                )
            }
        }

    override suspend fun add(row: SubmissionRow) =
        save(row.shop, row.outcome, row.note, row.photo, row.time)
}

@Module
@InstallIn(SingletonComponent::class)
object StoreModule {
    @Provides
    @Singleton
    fun store(@ApplicationContext context: Context, @IoDispatcher io: CoroutineDispatcher): SubmissionStore =
        PersistentSubmissions(submissionRepository(context, io), context.filesDir)
}
