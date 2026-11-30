package com.lessons.androidpractice.data

import com.lessons.androidpractice.di.DownloadClient
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

// Uses the download client (60 s timeout) instead of the API client (10 s)
class FileDownloader @Inject constructor(@DownloadClient private val client: OkHttpClient)
{
    val timeoutMillis: Int get() = client.callTimeoutMillis

    // Blocking call: run it on a background dispatcher
    fun download(url: String): ByteArray?
    {
        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            return if (response.isSuccessful) response.body?.bytes() else null
        }
    }
}
