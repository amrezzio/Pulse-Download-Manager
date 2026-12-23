package com.pulse.downloadmanager.data.cache

import android.content.Context
import coil.Coil
import coil.memory.MemoryCache
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ManhwaImageCache @Inject constructor(
    @ApplicationContext context: Context
) {

    private val imageLoader = Coil.imageLoader(context)

    fun clearPages(pageUrls: List<String>) {
        pageUrls.forEach { url ->
            imageLoader.memoryCache?.remove(
                MemoryCache.Key(cacheKey(url))
            )
        }
    }

    companion object {
        private const val KEY_PREFIX = "manhwa-page:"

        fun cacheKey(url: String): String {
            return "$KEY_PREFIX$url"
        }
    }
}