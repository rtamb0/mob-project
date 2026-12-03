package com.example.myapplication.data.repository

import com.example.myapplication.data.remote.JsonPlaceholderApiService
import com.example.myapplication.model.Post
import com.example.myapplication.model.PostDetail

class PostRepository(
    private val apiService: JsonPlaceholderApiService = JsonPlaceholderApiService()
) {
    suspend fun getPosts(): List<Post> {
        return apiService.fetchPosts()
    }

    suspend fun getPostDetail(postId: Int): PostDetail {
        val postDetail = apiService.fetchPostDetail(postId)
        val user = try {
            apiService.fetchUser(postDetail.userId)
        } catch (e: Exception) {
            null
        }
        return postDetail.copy(user = user)
    }
}
