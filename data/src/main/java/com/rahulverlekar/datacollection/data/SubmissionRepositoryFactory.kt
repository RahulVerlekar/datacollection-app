package com.rahulverlekar.datacollection.data

import android.content.Context
import androidx.room.Room
import com.rahulverlekar.datacollection.data.local.database.SubmissionDatabase
import com.rahulverlekar.datacollection.data.repository.RoomSubmissionRepository
import kotlinx.coroutines.CoroutineDispatcher

fun submissionRepository(context: Context, io: CoroutineDispatcher): RoomSubmissionRepository {
    val app = context.applicationContext
    val db = Room.databaseBuilder(app, SubmissionDatabase::class.java, "submissions.db").build()
    return RoomSubmissionRepository(db.submissions(), app, io)
}
