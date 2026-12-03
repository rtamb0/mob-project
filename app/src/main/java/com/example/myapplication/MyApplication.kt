package com.example.myapplication

import android.app.Application
import kotlin.getValue
import com.example.myapplication.data.repository.PostRepository
import com.example.myapplication.data.repository.UserRepository

class MyApplication : Application() {
    val postRepository by lazy { PostRepository() }
    val userRepository by lazy { UserRepository() }
}