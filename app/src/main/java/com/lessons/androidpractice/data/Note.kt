package com.lessons.androidpractice.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "note", indices = [Index("created_at")])
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    val pinned: Boolean = false
) {
    // UI-only flag, not stored in the database
    @Ignore
    var isSelected: Boolean = false
}
