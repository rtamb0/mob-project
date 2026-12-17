package com.example.myapplication.data.auth

/**
 * Data model representing an active user session.
 * Intentionally NOT Parcelable to prevent sensitive tokens from being leaked
 * through Android OS Bundle state serialization or Intent extras.
 */
data class UserSession(
    val userId: String,
    val username: String,
    val displayName: String,
    val accessToken: String,
    val refreshToken: String,
    val expirationTimeMillis: Long
) {
    fun isExpired(): Boolean {
        return System.currentTimeMillis() >= expirationTimeMillis
    }
}
