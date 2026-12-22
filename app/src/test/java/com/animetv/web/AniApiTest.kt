package com.animetv.web

import com.animetv.model.Anime
import com.animetv.model.AnimeDetail
import com.animetv.model.Episode
import com.animetv.scraper.ListingPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.net.HttpURLConnection
import java.net.URL

class AniApiTest {
    private val calls = mutableListOf<String>()
    private fun show(n: Int) = Anime("Phim $n", "phim-$n", "https://x/phim-$n", "https://x/wp-content/uploads/2024/10/p$n-300x450.webp", badge = "Tập $n")
    private val fake = object : AnimeSource {
        override fun updated(page: Int) = ListingPage(listOf(show(page)), page, 25).also { calls += "updated:$page" }
        override fun genre(slug: String, page: Int) = ListingPage(listOf(show(1)), page, 3).also { calls += "genre:$slug:$page" }
        override fun search(query: String, page: Int) = ListingPage(listOf(show(2)), page, 1).also { calls += "search:$query:$page" }
        override fun detail(slug: String) = AnimeDetail(show(7), "Mô tả", listOf("Tu Tiên"),
            listOf(Episode(2, "Tập 2", "u2"), Episode(1, "Tập 1", "u1"), Episode(1, "Tập 1", "u1b")), "Đang chiếu", "", "Tập 2")
    }
    private val api = AniApi(fake)

    @Test fun catalogPagesFollowSkip() {
        val json = api.catalog("hh-updated", "skip=40")
        assertEquals(listOf("updated:3"), calls)
        assertEquals(25, json.getJSONObject("pagination").getInt("totalPages"))
        val meta = json.getJSONArray("metas").getJSONObject(0)
        assertEquals("phim-3", meta.getString("id"))
        assertEquals("series", meta.getString("type"))
        assertEquals("Tập 3", meta.getString("releaseInfo"))
        assertEquals("https://x/wp-content/uploads/2024/10/p3.webp", meta.getString("background"))
    }

    @Test fun genreFilterAndSearchWinOverTheCatalog() {
        api.catalog("hh-updated", "genre=Huy%E1%BB%81n%20Huy%E1%BB%85n&skip=20")
        api.catalog("hh-genre-tu-tien", null)
        api.catalog("hh-updated", "search=ti%C3%AAn%20ngh%E1%BB%8Bch")
        assertEquals(listOf("genre:huyen-huyen:2", "genre:tu-tien:1", "search:tiên nghịch:1"), calls)
    }

    @Test fun curatedIsOnePage() {
        assertEquals(AniApi.CURATED.size, api.catalog("hh-curated", null).getJSONArray("metas").length())
        assertEquals(0, api.catalog("hh-curated", "skip=20").getJSONArray("metas").length())
    }

    @Test fun metaListsEachEpisodeOnceInOrder() {
        val meta = api.meta("phim-7").getJSONObject("meta")
        val videos = meta.getJSONArray("videos")
        assertEquals(2, videos.length())
        assertEquals("phim-7:1:1", videos.getJSONObject(0).getString("id"))
        assertEquals(2, videos.getJSONObject(1).getInt("episode"))
        assertEquals("Đang chiếu · Tập 2", meta.getString("releaseInfo"))
    }

    @Test fun serverAnswersAndRejectsUnknownCatalogs() {
        val server = AniServer.start(api)
        try {
            fun get(path: String) = (URL(server.baseUrl + path).openConnection() as HttpURLConnection).run { responseCode to (if (responseCode < 400) inputStream else errorStream).bufferedReader().readText() }
            val (code, body) = get("/catalog/series/hh-updated/skip=20.json")
            assertEquals(200, code); assertFalse(body.isEmpty())
            assertEquals(400, get("/catalog/series/nope.json").first)
            assertEquals(404, get("/stream/series/x.json").first)
        } finally { AniServer.stop() }
    }
}
