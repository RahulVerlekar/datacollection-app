package com.rahulverlekar.datacollection.data.sync

import com.rahulverlekar.datacollection.data.network.WebhookApi
import com.rahulverlekar.datacollection.domain.model.Outcome
import com.rahulverlekar.datacollection.domain.model.Submission
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WebhookApiTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun multipartIncludesOnlyPublicFieldsAndOptionalJpeg() = runBlocking {
        val file = temp.newFile("private.jpg").apply { writeText("sample-image") }
        val row = Submission("test-id", "local-only", "Test", Outcome.FollowUp, "Test note", file.name, 123)
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(201).setBody("Received"))
            server.enqueue(MockResponse().setResponseCode(400))
            val api = WebhookApi(server.url("/upload").toString(), temp.root)
            assertEquals(row.id, api.submit(row).acknowledgedId)
            val request = server.takeRequest()
            assertEquals(row.id, request.getHeader("Idempotency-Key"))
            val body = request.body.readUtf8()
            assertTrue(body.contains("name=\"submission\""))
            assertTrue(body.contains("FOLLOW_UP"))
            assertTrue(body.contains("name=\"photo\""))
            assertTrue(body.contains("sample-image"))
            assertFalse(body.contains("local-only"))
            assertFalse(body.contains("private.jpg"))
            assertFalse(body.contains("syncAttempts"))
            assertNull(api.submit(row.copy(photoPath = null)).acknowledgedId)
            assertFalse(server.takeRequest().body.readUtf8().contains("name=\"photo\""))
        }
    }
}
