
package com.lagradost.cloudstream3

import com.lagradost.cloudstream3.utils.*
import com.lagradost.cloudstream3.utils.AppUtils.parseJson
import org.jsoup.Jsoup
import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin


class MuseIndonesia : MainAPI() {
    override var mainUrl = "https://www.youtube.com"
    override var name = "Muse Indonesia"
    override var lang = "id"
    override val hasMainPage = true
    override val hasQuickSearch = true
    override val supportedTypes = setOf(TvType.Anime)

    override suspend fun getMainPage(
        page: Int,
        request: MainPageRequest
    ): HomePageResponse {
        val url = "$mainUrl/@MuseIndonesia/videos"
        val doc = app.get(url).document

        val items = doc.select("a#video-title")
            .mapNotNull { element ->
                val title = element.attr("title").ifBlank {
                    element.text()
                }
                val link = element.attr("href")
                if (title.isBlank() || link.isBlank()) return@mapNotNull null

                newAnimeSearchResponse(title, link, TvType.Anime) {
                    posterUrl = element.parent()
                        ?.selectFirst("img")
                        ?.attr("src")
                }
            }

        return newHomePageResponse(
            "Video Terbaru",
            items
        )
    }

    override suspend fun search(query: String): List<SearchResponse> {
        return emptyList()
    }

    override suspend fun load(url: String): LoadResponse? {
        return null
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        return false
    }
}

@CloudstreamPlugin
class MuseIndonesiaPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(MuseIndonesia())
    }
}
