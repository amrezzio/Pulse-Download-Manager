package com.pulse.downloadmanager.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface PulseRoute : NavKey {

    @Serializable
    data object Downloads : PulseRoute

    @Serializable
    data object Settings : PulseRoute

    @Serializable
    data object AboutProject : PulseRoute

    @Serializable
    data object Video : PulseRoute

    @Serializable
    data object Torrents : PulseRoute

    @Serializable
    data object Ftp : PulseRoute

    @Serializable
    data object Browse : PulseRoute

    @Serializable
    data object Share : PulseRoute
}

@Serializable
sealed interface BrowseRoute : PulseRoute {

    @Serializable
    data object Manhwa : BrowseRoute

    @Serializable
    data class MangaDetails(
        val slug: String,
        val sourceId: String?,
        val title: String,
        val coverUrl: String?
    ) : BrowseRoute

    @Serializable
    data class MangaReader(
        val slug: String,
        val sourceId: String?,
        val initialChapterKey: String
    ) : BrowseRoute

    @Serializable
    data object Podcasts : BrowseRoute

    @Serializable
    data class PodcastEpisodes(
        val title: String,
        val author: String,
        val feedUrl: String,
        val artworkUrl: String?
    ) : BrowseRoute

    @Serializable
    data object PodcastPlayer : BrowseRoute

    @Serializable
    data object Nyaa : BrowseRoute
}