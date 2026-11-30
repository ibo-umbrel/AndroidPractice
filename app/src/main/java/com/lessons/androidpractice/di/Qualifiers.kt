package com.lessons.androidpractice.di

import javax.inject.Qualifier

// OkHttpClient for normal API calls (short timeout)
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiClient

// OkHttpClient for file downloads (long timeout)
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DownloadClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher
