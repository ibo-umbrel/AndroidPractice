package com.lessons.androidpractice.di

import com.lessons.androidpractice.logging.LogcatLogger
import com.lessons.androidpractice.logging.Logger
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class LoggingModule
{
    // Change LogcatLogger to FileLogger here and every consumer of Logger follows
    @Binds
    abstract fun bindLogger(impl: LogcatLogger): Logger
}
