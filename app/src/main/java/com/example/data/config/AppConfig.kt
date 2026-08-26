package com.example.data.config

import com.example.BuildConfig

/**
 * Central configuration for Appwrite & Cloudinary services in World OS.
 * Loaded from BuildConfig / .env with graceful fallback defaults.
 */
object AppConfig {
  // Appwrite Service Configuration
  val APPWRITE_ENDPOINT: String = try {
    BuildConfig.APPWRITE_ENDPOINT.ifBlank { "https://sgp.cloud.appwrite.io/v1" }
  } catch (e: Throwable) {
    "https://sgp.cloud.appwrite.io/v1"
  }

  val APPWRITE_PROJECT_ID: String = try {
    BuildConfig.APPWRITE_PROJECT_ID.ifBlank { "6a819d830006565a2060" }
  } catch (e: Throwable) {
    "6a819d830006565a2060"
  }

  val APPWRITE_DATABASE_ID: String = try {
    BuildConfig.APPWRITE_DATABASE_ID.ifBlank { "6a81a5590036df2191b7" }
  } catch (e: Throwable) {
    "6a81a5590036df2191b7"
  }

  // Cloudinary Service Configuration
  val CLOUDINARY_CLOUD_NAME: String = try {
    BuildConfig.CLOUDINARY_CLOUD_NAME.ifBlank { "lbrsxxdz" }
  } catch (e: Throwable) {
    "lbrsxxdz"
  }

  val CLOUDINARY_UPLOAD_PRESET: String = try {
    BuildConfig.CLOUDINARY_UPLOAD_PRESET.ifBlank { "tfhvsnsl" }
  } catch (e: Throwable) {
    "tfhvsnsl"
  }

  val CLOUDINARY_API_KEY: String = try {
    BuildConfig.CLOUDINARY_API_KEY.ifBlank { "583454926449726" }
  } catch (e: Throwable) {
    "583454926449726"
  }

  // Cloudinary Base Upload URL
  fun getCloudinaryUploadUrl(): String {
    return "https://api.cloudinary.com/v1_1/$CLOUDINARY_CLOUD_NAME/image/upload"
  }

  // Cloudinary Optimized Image Delivery URL helper
  fun getTransformedImageUrl(publicIdOrUrl: String, width: Int = 400, quality: String = "auto"): String {
    if (publicIdOrUrl.startsWith("http://") || publicIdOrUrl.startsWith("https://")) {
      return publicIdOrUrl
    }
    return "https://res.cloudinary.com/$CLOUDINARY_CLOUD_NAME/image/upload/w_$width,q_$quality,f_auto/$publicIdOrUrl"
  }
}
