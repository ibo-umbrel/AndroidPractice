package com.lessons.androidpractice.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Module
@InstallIn(SingletonComponent::class)
object AppConfigModule
{
    // Must end with "/", otherwise Retrofit throws IllegalArgumentException
    @Provides
    @BaseUrl
    fun baseUrl(): String = "https://api.github.com/"

    @Provides
    @IoDispatcher
    fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
