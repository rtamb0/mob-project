package com.example.myapplication.data.auth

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
