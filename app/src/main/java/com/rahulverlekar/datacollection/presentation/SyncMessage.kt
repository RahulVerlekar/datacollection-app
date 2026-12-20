package com.rahulverlekar.datacollection.presentation

import android.content.Context
import com.rahulverlekar.datacollection.R
import com.rahulverlekar.datacollection.sync.SyncNotice

fun SyncNotice.message(context: Context): String = with(context) {
    when (this@message) {
        SyncNotice.Unconfigured -> getString(R.string.sync_setup)
        SyncNotice.Offline -> getString(R.string.sync_interrupted)
        SyncNotice.Failed -> getString(R.string.sync_failed)
        is SyncNotice.Finished -> when {
            result.interrupted -> getString(R.string.sync_interrupted)
            result.failed == 0 -> resources.getQuantityString(R.plurals.sync_success, result.synced, result.synced)
            result.failed == 1 && result.synced == 0 -> getString(R.string.sync_failed)
            else -> getString(R.string.sync_summary, result.synced, result.failed)
        }
    }
}
