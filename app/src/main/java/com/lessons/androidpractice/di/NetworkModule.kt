package com.lessons.androidpractice.di

import com.lessons.androidpractice.BuildConfig
import com.lessons.androidpractice.data.GitHubService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

private const val API_TIMEOUT_SECONDS = 10L
private const val DOWNLOAD_TIMEOUT_SECONDS = 60L

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule
{
    @Provides
    @Singleton
    @ApiClient
    fun apiClient(): OkHttpClient
    {
        println("created OkHttpClient (api)")
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .callTimeout(API_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @DownloadClient
    fun downloadClient(): OkHttpClient
    {
        println("created OkHttpClient (download)")
        return OkHttpClient.Builder()
            .callTimeout(DOWNLOAD_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun retrofit(@ApiClient client: OkHttpClient, @BaseUrl baseUrl: String): Retrofit
    {
        println("created Retrofit")
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun gitHubService(retrofit: Retrofit): GitHubService
    {
        println("created GitHubService")
        return retrofit.create(GitHubService::class.java)
    }
}
