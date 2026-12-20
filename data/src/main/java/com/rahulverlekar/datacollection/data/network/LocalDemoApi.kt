package com.rahulverlekar.datacollection.data.network

import com.rahulverlekar.datacollection.domain.model.Submission

/** In-process acknowledgement for the isolated demo build. No HTTP or file access. */
object LocalDemoApi : NetworkApi {
    override suspend fun submit(entry: Submission) = mapAcknowledgement(200, entry.id)
}
