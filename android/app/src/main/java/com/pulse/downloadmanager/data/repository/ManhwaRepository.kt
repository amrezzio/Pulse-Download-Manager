package com.pulse.downloadmanager.data.repository

import com.pulse.downloadmanager.engine.MangaChapter
import com.pulse.downloadmanager.engine.MangaDetails
import com.pulse.downloadmanager.engine.MangaItem
import com.pulse.downloadmanager.engine.ManhwaEngine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ManhwaRepository @Inject constructor() {

    suspend fun search(query: String): List<MangaItem> {
        return ManhwaEngine.search(query)
    }

    suspend fun details(
        slug: String,
        sourceId: String?
    ): MangaDetails {
        return ManhwaEngine.details(slug, sourceId)
    }

    suspend fun readChapter(
        slug: String,
        chapterKey: String
    ): List<String> {
        return ManhwaEngine.readChapter(slug, chapterKey)
    }

    fun enqueueChapter(
        details: MangaDetails,
        chapter: MangaChapter
    ) {
        ManhwaEngine.enqueueChapter(details, chapter)
    }
}