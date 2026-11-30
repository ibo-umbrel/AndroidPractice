package com.lessons.androidpractice.di

import com.lessons.androidpractice.BuildConfig
import com.lessons.androidpractice.data.FakeNoteRepository
import com.lessons.androidpractice.data.GitHubUserRepository
import com.lessons.androidpractice.data.NoteRepository
import com.lessons.androidpractice.data.RoomNoteRepository
import com.lessons.androidpractice.data.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule
{
    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: GitHubUserRepository): UserRepository

    companion object
    {
        // Real Room repository by default. A debug build made with -PfakeData=true uses the
        // in-memory fake with sample notes. Provider<> means only the chosen one is created.
        @Provides
        @Singleton
        fun noteRepository(
            room: Provider<RoomNoteRepository>,
            fake: Provider<FakeNoteRepository>
        ): NoteRepository = if (BuildConfig.USE_FAKE_DATA) fake.get() else room.get()
    }
}
