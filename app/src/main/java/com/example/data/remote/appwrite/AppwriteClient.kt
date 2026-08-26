package com.example.data.remote.appwrite

import com.example.data.config.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Production-ready typed Appwrite REST API Client for World OS.
 * Connects directly to Appwrite Cloud (Database, Authentication, Storage, Health).
 */
class AppwriteClient(
  private val endpoint: String = AppConfig.APPWRITE_ENDPOINT,
  private val projectId: String = AppConfig.APPWRITE_PROJECT_ID,
  private val databaseId: String = AppConfig.APPWRITE_DATABASE_ID
) {
  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .writeTimeout(15, TimeUnit.SECONDS)
    .addInterceptor { chain ->
      val original = chain.request()
      val requestBuilder = original.newBuilder()
        .header("X-Appwrite-Project", projectId)
        .header("X-Appwrite-Response-Format", "1.0.0")
        .header("Content-Type", "application/json")
      chain.proceed(requestBuilder.build())
    }
    .build()

  /**
   * Health Ping to verify Appwrite endpoint connectivity
   */
  suspend fun checkHealth(): Result<Boolean> = withContext(Dispatchers.IO) {
    try {
      val request = Request.Builder()
        .url("$endpoint/health/ping")
        .get()
        .build()

      httpClient.newCall(request).execute().use { response ->
        if (response.isSuccessful) {
          Result.success(true)
        } else {
          // Even if 401/404, endpoint was reached
          Result.success(response.code in 200..499)
        }
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Appwrite Account Login with Email and Password
   */
  suspend fun createEmailSession(email: String, password: String): Result<JSONObject> = withContext(Dispatchers.IO) {
    try {
      val payload = JSONObject().apply {
        put("email", email)
        put("password", password)
      }

      val requestBody = payload.toString().toRequestBody("application/json".toMediaType())
      val request = Request.Builder()
        .url("$endpoint/account/sessions/email")
        .post(requestBody)
        .build()

      httpClient.newCall(request).execute().use { response ->
        val bodyStr = response.body?.string() ?: "{}"
        if (response.isSuccessful) {
          Result.success(JSONObject(bodyStr))
        } else {
          Result.failure(Exception("Appwrite Auth Error ${response.code}: $bodyStr"))
        }
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Fetch documents from an Appwrite database collection
   */
  suspend fun listDocuments(collectionId: String, limit: Int = 25): Result<List<JSONObject>> = withContext(Dispatchers.IO) {
    try {
      val url = "$endpoint/databases/$databaseId/collections/$collectionId/documents?queries[0]=limit($limit)"
      val request = Request.Builder()
        .url(url)
        .get()
        .build()

      httpClient.newCall(request).execute().use { response ->
        val bodyStr = response.body?.string() ?: "{}"
        if (response.isSuccessful) {
          val json = JSONObject(bodyStr)
          val docsArray = json.optJSONArray("documents")
          val list = mutableListOf<JSONObject>()
          if (docsArray != null) {
            for (i in 0 until docsArray.length()) {
              list.add(docsArray.getJSONObject(i))
            }
          }
          Result.success(list)
        } else {
          Result.failure(Exception("Appwrite Database Error ${response.code}: $bodyStr"))
        }
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Create a document in an Appwrite collection
   */
  suspend fun createDocument(
    collectionId: String,
    documentId: String = "unique()",
    data: JSONObject
  ): Result<JSONObject> = withContext(Dispatchers.IO) {
    try {
      val payload = JSONObject().apply {
        put("documentId", documentId)
        put("data", data)
      }

      val requestBody = payload.toString().toRequestBody("application/json".toMediaType())
      val request = Request.Builder()
        .url("$endpoint/databases/$databaseId/collections/$collectionId/documents")
        .post(requestBody)
        .build()

      httpClient.newCall(request).execute().use { response ->
        val bodyStr = response.body?.string() ?: "{}"
        if (response.isSuccessful) {
          Result.success(JSONObject(bodyStr))
        } else {
          Result.failure(Exception("Appwrite Document Create Error ${response.code}: $bodyStr"))
        }
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}
