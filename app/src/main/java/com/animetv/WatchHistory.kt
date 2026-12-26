package com.animetv

import android.content.Context
import com.animetv.model.Anime
import org.json.JSONObject

/**
 * Last episode opened per series, stored on the device only, with how far into it the viewer got
 * ([position] and [duration] in seconds; 0 when unknown).
 */
data class WatchEntry(
    val anime: Anime,
    val episode: Int,
    val updatedAt: Long,
    val position: Int = 0,
    val duration: Int = 0,
) {
    /** Where to start this episode again: 0 for the first half minute or when it was watched to the end. */
    val resumeAt: Int
        get() {
            if (position < WatchHistory.MIN_RESUME_SEC || duration <= 0) return 0
            val done = position > duration - WatchHistory.END_MARGIN_SEC || position.toDouble() / duration > 0.95
            return if (done) 0 else position
        }
}

object WatchHistory {
    private const val PREFS = "watch_history"
    private const val MAX_ENTRIES = 20
    /** Same rule as CineBolt: under 30 s in, or within the last 90 s or 5 %, starts from the beginning. */
    internal const val MIN_RESUME_SEC = 30
    internal const val END_MARGIN_SEC = 90

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun record(context: Context, anime: Anime, episode: Int) {
        if (anime.slug.isBlank() || episode <= 0) return
        // Reopening the same episode keeps its saved position, so Resume still works.
        val same = get(context, anime.slug)?.takeIf { it.episode == episode }
        val json = JSONObject()
            .put("title", anime.title)
            .put("slug", anime.slug)
            .put("url", anime.url)
            .put("poster", anime.posterUrl)
            .put("episode", episode)
            .put("at", System.currentTimeMillis())
            .put("pos", same?.position ?: 0)
            .put("dur", same?.duration ?: 0)
        val editor = prefs(context).edit().putString(anime.slug, json.toString())
        // Keep the store small: drop the oldest series beyond the limit.
        recent(context).filter { it.anime.slug != anime.slug }
            .drop(MAX_ENTRIES - 1)
            .forEach { editor.remove(it.anime.slug) }
        editor.apply()
    }

    /** Saves how far into [episode] the viewer is; ignored unless that episode is the series' last one opened. */
    fun saveProgress(context: Context, slug: String, episode: Int, position: Int, duration: Int) {
        if (duration <= 0 || position < 0) return
        val raw = prefs(context).getString(slug, null) ?: return
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return
        if (json.optInt("episode") != episode) return
        json.put("pos", position).put("dur", duration).put("at", System.currentTimeMillis())
        prefs(context).edit().putString(slug, json.toString()).apply()
    }

    fun get(context: Context, slug: String): WatchEntry? = parse(prefs(context).getString(slug, null))

    /** Forgets one series ("Xoá khỏi Xem tiếp" in the screens); unknown slugs are a no-op. */
    fun remove(context: Context, slug: String) {
        prefs(context).edit().remove(slug).apply()
    }

    fun recent(context: Context): List<WatchEntry> =
        prefs(context).all.values.mapNotNull { parse(it as? String) }.sortedByDescending { it.updatedAt }

    private fun parse(raw: String?): WatchEntry? = runCatching {
        val json = JSONObject(raw ?: return null)
        WatchEntry(
            Anime(json.getString("title"), json.getString("slug"), json.optString("url"), json.optString("poster")),
            json.getInt("episode"),
            json.optLong("at"),
            json.optInt("pos"),
            json.optInt("dur"),
        )
    }.getOrNull()
}
