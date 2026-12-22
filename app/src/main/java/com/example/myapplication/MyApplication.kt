package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.local.database.AppDatabase
import com.example.myapplication.data.repository.LocationRepository
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.PostRepository
import com.example.myapplication.data.repository.UserRepository

class MyApplication : Application() {

    val database by lazy {
        AppDatabase.getDatabase(this)
    }

    val postRepository by lazy {
        PostRepository(database.postDao())
    }

    val userRepository by lazy {
        UserRepository()
    }

    val authRepository by lazy {
        AuthRepository()
    }

    val locationRepository by lazy {
        LocationRepository(this)
    }
}
