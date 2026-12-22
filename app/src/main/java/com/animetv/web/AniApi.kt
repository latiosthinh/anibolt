package com.animetv.web

import com.animetv.model.Anime
import com.animetv.model.AnimeDetail
import com.animetv.scraper.HhpandaScraper
import com.animetv.scraper.ListingPage
import com.animetv.scraper.SiteConfig
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder

/** Where the shared TV screens get their anime: hhpanda by default, a fake in tests. */
interface AnimeSource {
    fun updated(page: Int): ListingPage
    fun genre(slug: String, page: Int): ListingPage
    fun search(query: String, page: Int): ListingPage
    fun detail(slug: String): AnimeDetail
}

object HhpandaSource : AnimeSource {
    override fun updated(page: Int) = HhpandaScraper.fetchUpdated(page)
    override fun genre(slug: String, page: Int) = HhpandaScraper.fetchGenre(slug, page)
    override fun search(query: String, page: Int) = HhpandaScraper.search(query, page)
    override fun detail(slug: String) = HhpandaScraper.fetchDetail(slug)
}

/**
 * Answers the shared screens (ui/app.js, the same screens as CineBolt) in the catalog/meta shape they read:
 * `/catalog/series/<id>[/<extra>].json` → `{metas, pagination}` and `/meta/series/<slug>.json` → `{meta}`.
 *
 * Catalog ids: `hh-updated` (newest first), `hh-curated` (hand-picked), `hh-genre-<slug>` (one genre).
 * Extras: `search=<text>`, `genre=<name from [GENRES]>` and `skip=<n>` (20 titles per provider page).
 */
class AniApi(private val source: AnimeSource = HhpandaSource) {

    fun catalog(id: String, extra: String?): JSONObject {
        val params = parseExtra(extra)
        val page = (params["skip"]?.toIntOrNull() ?: 0).coerceAtLeast(0) / PAGE_SIZE + 1
        val search = params["search"]?.trim().orEmpty()
        val genre = params["genre"]?.let { name -> GENRES.firstOrNull { it.second == name }?.first }
        val listing: ListingPage = when {
            search.isNotEmpty() -> source.search(search, page)
            genre != null -> source.genre(genre, page)
            id == "hh-curated" -> ListingPage(if (page == 1) CURATED else emptyList(), page, 1)
            id.startsWith("hh-genre-") -> source.genre(id.removePrefix("hh-genre-"), page)
            id == "hh-updated" -> source.updated(page)
            else -> throw IllegalArgumentException("Unknown catalog $id")
        }
        return JSONObject()
            .put("metas", JSONArray(listing.items.map(::metaOf)))
            .put("pagination", JSONObject().put("page", listing.page).put("totalPages", listing.totalPages))
    }

    fun meta(slug: String): JSONObject {
        require(slug.matches(SLUG)) { "Bad id" }
        val detail = source.detail(slug)
        val meta = metaOf(detail.anime)
            .put("description", detail.description.ifBlank { null })
            .put("genres", JSONArray(detail.genres))
            .put("releaseInfo", listOf(detail.status, detail.latestEpisode).filter { it.isNotBlank() }.joinToString(" · "))
            .put("videos", JSONArray(detail.episodes.distinctBy { it.number }.sortedBy { it.number }.map { ep ->
                JSONObject().put("id", "$slug:1:${ep.number}").put("title", ep.title.ifBlank { "Tập ${ep.number}" })
                    .put("season", 1).put("episode", ep.number)
            }))
        return JSONObject().put("meta", meta)
    }

    private fun metaOf(a: Anime): JSONObject = JSONObject()
        .put("id", a.slug)
        .put("type", "series")
        .put("name", a.title)
        .put("originalName", a.originalTitle)
        .put("poster", a.posterUrl.ifBlank { null })
        .put("background", fullSize(a.posterUrl).ifBlank { null })
        .put("releaseInfo", listOf(a.badge, a.quality).filter { it.isNotBlank() }.joinToString(" · "))

    companion object {
        const val PAGE_SIZE = 20
        internal val SLUG = Regex("[a-z0-9][a-z0-9/-]*")
        private val WP_SIZE = Regex("-\\d+x\\d+(?=\\.\\w+$)")

        /** WordPress thumbnails end in "-300x450"; without it the address is the full-size upload, sharp enough for a backdrop. */
        fun fullSize(url: String) = url.replace(WP_SIZE, "")

        fun parseExtra(extra: String?): Map<String, String> =
            extra.orEmpty().removeSuffix(".json").split('&').mapNotNull { part ->
                val i = part.indexOf('=')
                if (i <= 0) null else part.substring(0, i) to runCatching { URLDecoder.decode(part.substring(i + 1), "UTF-8") }.getOrDefault(part.substring(i + 1))
            }.toMap()

        /** The provider's genres: slug to the name the screens show (the same list as the genre filter in ui/app.js). */
        val GENRES = listOf(
            "tu-tien" to "Tu Tiên", "kiem-hiep" to "Kiếm Hiệp", "co-trang" to "Cổ Trang", "huyen-huyen" to "Huyền Huyễn",
            "khoa-huyen" to "Khoa Huyễn", "ky-ao" to "Kỳ Ảo", "huyen-nghi" to "Huyền Nghi", "canh-ky" to "Cạnh Kỹ",
            "da-su" to "Dã Sử", "do-thi" to "Đô Thị", "dong-nhan" to "Đồng Nhân", "hoat-hinh" to "Hoạt Hình",
        )

        private fun curated(title: String, slug: String, poster: String, originalTitle: String = "") =
            Anime(title, slug, SiteConfig.seriesUrl(slug), SiteConfig.uploadUrl(poster), originalTitle = originalTitle)

        /** Hand-picked series for the home screen; titles match the provider's own Vietnamese names. */
        val CURATED = listOf(
            curated("Tiên Nghịch", "tien-nghich", "2024/10/tien-nghich-5-300x450.webp", originalTitle = "Xian Ni"),
            curated("Đấu Phá Thương Khung Phần 5", "dau-pha-thuong-khung-phan-5", "2024/10/Dau-Pha-Thuong-Khung-Phan-5-1-300x450.webp", originalTitle = "Fights Break Sphere"),
            curated("Mục Thần Ký", "muc-than-ky", "2024/10/Muc-Than-Ky-12-hhkungfu-300x450.webp"),
            curated("Thế Giới Hoàn Mỹ", "the-gioi-hoan-my", "2024/10/the-gioi-hoan-my-256-300x450.webp"),
            curated("Phàm Nhân Tu Tiên", "pham-nhan-tu-tien", "2024/10/Pham-Nhan-Tu-Tien-300x450.webp"),
            curated("Già Thiên", "gia-thien", "2024/10/gia-thien-292-300x450.webp"),
            curated("Thôn Phệ Tinh Không Phần 2", "thon-phe-tinh-khong-phan-2", "2024/10/thon-phe-tinh-khong-phan-2-295-300x450.webp"),
            curated("Đấu La Đại Lục 2: Tuyệt Thế Đường Môn", "dau-la-dai-luc-2-tuyet-the-duong-mon", "2024/10/dau-la-dai-luc-2-tuyet-the-duong-mon-210.jpg"),
        )
    }
}
