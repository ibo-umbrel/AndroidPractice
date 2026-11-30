package com.lessons.androidpractice.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// Keys that are not here (html_url, type, ...) are ignored by Gson.
// The same class is also the Room cache table.
@Entity(tableName = "user")
data class User(
    @PrimaryKey val id: Int,
    val login: String,
    @SerializedName("avatar_url")
    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String?
)
