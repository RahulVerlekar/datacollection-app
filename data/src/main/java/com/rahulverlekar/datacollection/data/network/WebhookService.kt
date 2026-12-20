package com.rahulverlekar.datacollection.data.network

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Url

internal interface WebhookService {
    @Multipart
    @POST
    suspend fun post(
        @Url endpoint: String,
        @Header("Idempotency-Key") id: String,
        @Part submission: MultipartBody.Part,
        @Part photo: MultipartBody.Part?
    ): Response<ResponseBody>
}
