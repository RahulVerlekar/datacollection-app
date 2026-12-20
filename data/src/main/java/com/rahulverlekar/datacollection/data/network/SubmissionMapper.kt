package com.rahulverlekar.datacollection.data.network

import com.google.gson.JsonObject
import com.rahulverlekar.datacollection.domain.model.Submission

// Explicit allowlist keeps local IDs, file paths and retry metadata on the phone.
internal fun Submission.toPayload() = JsonObject().apply {
    addProperty("id", id)
    addProperty("shopName", shopName)
    addProperty("outcome", outcome.name.replace(Regex("([a-z])([A-Z])"), "$1_$2").uppercase())
    addProperty("note", note)
    addProperty("createdAt", createdAt)
}.toString()

// Webhook.site acknowledges HTTP delivery but doesn't echo our submission ID.
internal fun mapAcknowledgement(code: Int, id: String) =
    UploadResponse(code, id.takeIf { code in 200..299 })
