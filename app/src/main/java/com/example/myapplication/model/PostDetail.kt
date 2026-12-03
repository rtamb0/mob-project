package com.example.myapplication.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class PostDetail(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val user: User? = null
) : Parcelable
