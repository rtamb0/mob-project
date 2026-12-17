package com.example.myapplication.model

data class UserSession(
    val userId: String,
    val username: String,
    val displayName: String,
    val token: String,
    val refreshToken: String,
    val expirationTimeMillis: Long
) {
    fun isExpired(): Boolean {
        return System.currentTimeMillis() >= expirationTimeMillis
    }
}
