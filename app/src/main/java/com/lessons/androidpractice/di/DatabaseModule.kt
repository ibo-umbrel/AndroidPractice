package com.lessons.androidpractice.di

import android.content.Context
import androidx.room.Room
import com.lessons.androidpractice.data.AppDatabase
import com.lessons.androidpractice.data.NoteDao
import com.lessons.androidpractice.data.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule
{
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase
    {
        println("created AppDatabase")
        return Room.databaseBuilder(context, AppDatabase::class.java, "notes.db")
            // Practice app: drop old tables instead of writing a migration
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    fun noteDao(db: AppDatabase): NoteDao = db.noteDao()

    @Provides
    fun userDao(db: AppDatabase): UserDao = db.userDao()
}
