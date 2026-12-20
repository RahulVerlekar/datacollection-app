package com.rahulverlekar.datacollection.sync

import com.rahulverlekar.datacollection.data.sync.SyncResult

sealed interface SyncNotice {
    data object Unconfigured : SyncNotice
    data object Offline : SyncNotice
    data object Failed : SyncNotice
    data class Finished(val result: SyncResult, val automatic: Boolean) : SyncNotice
}
