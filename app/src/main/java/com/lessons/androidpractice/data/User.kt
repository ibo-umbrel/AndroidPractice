package com.lessons.androidpractice.data

import com.google.gson.annotations.SerializedName

// Keys that are not here (html_url, type, ...) are ignored by Gson
data class User(
    val id: Int,
    val login: String,
    @SerializedName("avatar_url")
    val avatarUrl: String?
)
