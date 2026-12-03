package com.example.myapplication.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class Post(
    val id: Int,
    var user: User? = null,
    val userId: Int,
    val title: String,
    val body: String
) : Parcelable
