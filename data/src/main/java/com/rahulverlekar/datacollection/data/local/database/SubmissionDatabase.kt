package com.rahulverlekar.datacollection.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rahulverlekar.datacollection.data.local.dao.SubmissionDao
import com.rahulverlekar.datacollection.data.local.entity.SubmissionEntity

// Room's built-in enum converters persist names as TEXT.
@Database(entities = [SubmissionEntity::class], version = 1, exportSchema = true)
internal abstract class SubmissionDatabase : RoomDatabase() {
    abstract fun submissions(): SubmissionDao
}
