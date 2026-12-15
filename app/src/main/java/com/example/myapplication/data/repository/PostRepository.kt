package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.PostDao
import com.example.myapplication.data.local.entity.PostEntity
import com.example.myapplication.data.remote.JsonPlaceholderApiService
import com.example.myapplication.model.Post
import com.example.myapplication.model.PostDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PostRepository(
    private val postDao: PostDao,
    private val apiService: JsonPlaceholderApiService = JsonPlaceholderApiService(),
) {
    fun observePosts(): Flow<List<Post>> {
        return postDao.observeAll().map { entities ->
            entities.map { entity ->
                Post(
                    id = entity.id,
                    userId = entity.userId,
                    title = entity.title,
                    body = entity.body
                )
            }
        }
    }

    suspend fun refreshPosts() {
        val posts = apiService.fetchPosts()

        val entities = posts.map { post ->
            PostEntity(
                id = post.id,
                userId = post.userId,
                title = post.title,
                body = post.body
            )
        }

        postDao.replaceAll(entities)
    }

    suspend fun getPostDetail(postId: Int): PostDetail {
        val postDetail = apiService.fetchPostDetail(postId)

        val user = try {
            apiService.fetchUser(postDetail.userId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

        return postDetail.copy(user = user)
    }
}