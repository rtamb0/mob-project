package com.example.myapplication.data.remote

import com.example.myapplication.model.Post
import com.example.myapplication.model.PostDetail
import com.example.myapplication.model.User
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface JsonPlaceholderApi {
    @GET("posts")
    suspend fun getPosts(): List<Post>

    @GET("posts/{id}")
    suspend fun getPostDetail(@Path("id") postId: Int): PostDetail

    @GET("users")
    suspend fun getUsers(): List<User>

    @GET("users/{id}")
    suspend fun getUser(@Path("id") userId: Int): User
}

class JsonPlaceholderApiService(
    baseUrl: String = "https://jsonplaceholder.typicode.com/"
) {
    private val json = Json { ignoreUnknownKeys = true }

    val api: JsonPlaceholderApi by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(JsonPlaceholderApi::class.java)
    }

    suspend fun fetchPosts(): List<Post> = api.getPosts()

    suspend fun fetchPostDetail(postId: Int): PostDetail = api.getPostDetail(postId)

    suspend fun fetchUsers(): List<User> = api.getUsers()

    suspend fun fetchUser(userId: Int): User = api.getUser(userId)
}
