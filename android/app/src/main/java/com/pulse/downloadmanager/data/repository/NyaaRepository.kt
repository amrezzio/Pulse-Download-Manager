package com.pulse.downloadmanager.data.repository

import com.pulse.downloadmanager.engine.HttpUtil
import com.pulse.downloadmanager.engine.NyaaEngine
import com.pulse.downloadmanager.engine.NyaaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NyaaRepository @Inject constructor() {

    suspend fun feed(query: String): List<NyaaItem> {
        return NyaaEngine.feed(query)
    }

    suspend fun fetchTorrentBytes(url: String): ByteArray =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .build()

            HttpUtil.client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code}")
                }

                response.body?.bytes()
                    ?: throw IllegalStateException("Empty torrent file")
            }
        }
}