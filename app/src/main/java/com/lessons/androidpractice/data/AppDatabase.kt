package com.lessons.androidpractice.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Note::class, User::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun userDao(): UserDao
}
