package com.rahulverlekar.datacollection.data.network

import com.rahulverlekar.datacollection.domain.model.Submission

fun interface NetworkApi {
    suspend fun submit(entry: Submission): UploadResponse
}

data class UploadResponse(val code: Int, val acknowledgedId: String?)
