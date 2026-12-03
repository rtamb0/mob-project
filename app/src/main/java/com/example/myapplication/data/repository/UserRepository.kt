package com.example.myapplication.data.repository

import com.example.myapplication.data.remote.JsonPlaceholderApiService
import com.example.myapplication.model.User

class UserRepository(
    private val apiService: JsonPlaceholderApiService = JsonPlaceholderApiService()
) {
    suspend fun getUsers(): List<User> {
        return apiService.fetchUsers()
    }

    suspend fun getUserById(userId: Int): User {
        return apiService.fetchUser(userId)
    }
}
