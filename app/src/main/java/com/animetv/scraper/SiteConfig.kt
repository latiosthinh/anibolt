package com.animetv.scraper

/**
 * The one place that names the provider site. When hhpanda moves to a new domain, change [BASE_URL] here;
 * the scraper and the curated home row both build their addresses from it.
 */
object SiteConfig {
    const val BASE_URL = "https://hhpanda.st"

    /** A desktop browser's agent: the provider serves its full listing markup to it. */
    const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    /** A series page on the provider, e.g. `seriesUrl("tien-nghich")`. */
    fun seriesUrl(slug: String) = "$BASE_URL/$slug"

    /** An image under the provider's WordPress uploads folder, e.g. `uploadUrl("2024/10/a.webp")`. */
    fun uploadUrl(path: String) = "$BASE_URL/wp-content/uploads/$path"
}

/** The provider answered with an HTTP error, so callers can act on [code] instead of matching message text. */
class HttpStatusException(val code: Int, what: String) : IllegalStateException("$what unavailable ($code)")
