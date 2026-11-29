package com.shary.app.infrastructure.services.cloud

import com.google.android.gms.tasks.Tasks
import com.google.firebase.appcheck.FirebaseAppCheck
import com.shary.app.core.domain.types.enums.StatusDataSentDb
import okhttp3.Headers.Companion.toHeaders
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object Utils {

    fun authBearerHeader(token: String?, requestId: String? = null): Map<String, String> {
        val headers = mutableMapOf<String, String>()
        if (!token.isNullOrBlank()) {
            headers["Authorization"] = "Bearer $token"
        }
        if (!requestId.isNullOrBlank()) {
            headers[Constants.HEADER_X_REQUEST_ID] = requestId
        }
        runCatching {
            val token = Tasks.await(
                FirebaseAppCheck.getInstance().getAppCheckToken(false),
                5,
                TimeUnit.SECONDS
            ).token
            if (token.isNotBlank()) {
                headers[Constants.HEADER_X_FIREBASE_APP_CHECK] = token
            }
        }
        return headers
    }

    fun buildPostRequest(
        url: String,
        jsonPayload: String,
        headers: Map<String, String> = emptyMap()
    ): Request {
        val requestBody = jsonPayload.toRequestBody("application/json".toMediaType())
        return Request.Builder()
            .url(url)
            .post(requestBody)
            .headers(headers.toHeaders())
            .build()
    }


    fun evaluateStatusCode(code: Int): StatusDataSentDb {
        return when (code) {
            200 -> StatusDataSentDb.SUCCESS
            201 -> StatusDataSentDb.STORED
            400 -> StatusDataSentDb.MISSING_FIELD
            401, 403 -> StatusDataSentDb.FORBIDDEN
            404 -> StatusDataSentDb.NOT_FOUND
            409 -> StatusDataSentDb.EXISTS
            else -> StatusDataSentDb.ERROR
        }
    }
}
