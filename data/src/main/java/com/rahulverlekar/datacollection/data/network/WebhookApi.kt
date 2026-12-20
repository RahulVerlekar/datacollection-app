package com.rahulverlekar.datacollection.data.network

import com.rahulverlekar.datacollection.domain.model.Submission
import java.io.File
import java.io.FileNotFoundException
import java.util.concurrent.TimeUnit
import okhttp3.Headers.Companion.headersOf
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit

class WebhookApi(private val endpoint: String, private val filesDir: File) : NetworkApi {
    private val service = Retrofit.Builder()
        .baseUrl("https://webhook.site/")
        .client(OkHttpClient.Builder()
            .retryOnConnectionFailure(false)
            .followRedirects(false)
            .callTimeout(30, TimeUnit.SECONDS)
            .build())
        .build().create(WebhookService::class.java)

    override suspend fun submit(entry: Submission): UploadResponse {
        val json = MultipartBody.Part.create(
            headersOf("Content-Disposition", "form-data; name=\"submission\""),
            entry.toPayload().toRequestBody("application/json".toMediaType())
        )
        val photo = entry.photoPath?.let { path ->
            val file = File(filesDir, path)
            if (!file.isFile) throw FileNotFoundException()
            MultipartBody.Part.createFormData("photo", "shop.jpg", file.asRequestBody("image/jpeg".toMediaType()))
        }
        val response = service.post(endpoint, entry.id, json, photo)
        response.body()?.close()
        response.errorBody()?.close()
        return mapAcknowledgement(response.code(), entry.id)
    }
}
