package com.animetv

import android.annotation.SuppressLint
import android.app.UiModeManager
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.InputMethodManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.animetv.scraper.HhpandaScraper
import com.animetv.web.AniApi
import com.animetv.web.AniServer
import com.bolt.core.platform.BoltLaunchUrl
import com.bolt.core.platform.FormFactor
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors

/**
 * Hosts the same screens as CineBolt (assets/web, copied from ui/ by scripts/sync-ui.cjs) with AniBolt's anime data
 * from [AniServer]. Playing an episode hands over to the native [PlayerActivity], which knows how to drive hhpanda's
 * player; what was watched comes back to the page from [WatchHistory] each time this screen returns.
 */
class MainActivity : FragmentActivity() {
    private lateinit var webView: WebView
    private val worker = Executors.newSingleThreadExecutor()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AniServer.start(AniApi())

        webView = WebView(this).apply {
            @Suppress("deprecation")
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(false)
                builtInZoomControls = false
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = false
            }
            webChromeClient = WebChromeClient()
            addJavascriptInterface(Bridge(), "AniBolt")
            // Same colour as the page and splash, so there is no white frame before the first paint.
            setBackgroundColor(0xFF090909.toInt())
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
            val uiMode = (getSystemService(UI_MODE_SERVICE) as? UiModeManager)?.currentModeType
            val isTv = uiMode == Configuration.UI_MODE_TYPE_TELEVISION
            val formFactor = FormFactor.resolve(isTv, resources.configuration.smallestScreenWidthDp)
            loadUrl(BoltLaunchUrl.build("file:///android_asset/web/index.html", AniServer.url, formFactor))
        }
        setContentView(webView)
    }

    /** Called from the page (window.AniBolt). Methods run on a WebView thread, so UI work is posted. */
    private inner class Bridge {
        @JavascriptInterface
        fun showKeyboard() {
            webView.post {
                (getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager)
                    ?.showSoftInput(webView, InputMethodManager.SHOW_IMPLICIT)
            }
        }

        /** [episode] 0 means "continue": the episode last opened for this series, or else the first one. */
        @JavascriptInterface
        fun play(slug: String, episode: Int, title: String, poster: String) {
            if (!AniApi.SLUG.matches(slug)) return
            worker.execute {
                val detail = runCatching { HhpandaScraper.fetchDetail(slug) }.getOrNull()
                val series = detail?.episodes?.distinctBy { it.number }?.sortedBy { it.number }.orEmpty()
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    if (series.isEmpty()) {
                        Toast.makeText(this@MainActivity, R.string.player_state_failed, Toast.LENGTH_SHORT).show()
                        return@runOnUiThread
                    }
                    val wanted = if (episode > 0) episode else WatchHistory.get(this@MainActivity, slug)?.episode ?: series.first().number
                    val index = series.indexOfFirst { it.number == wanted }.takeIf { it >= 0 } ?: 0
                    startActivity(Intent(this@MainActivity, PlayerActivity::class.java).apply {
                        putStringArrayListExtra(PlayerActivity.EXTRA_URLS, ArrayList(series.map { it.url }))
                        putExtra(PlayerActivity.EXTRA_NUMBERS, series.map { it.number }.toIntArray())
                        putExtra(PlayerActivity.EXTRA_INDEX, index)
                        putExtra(PlayerActivity.EXTRA_SLUG, slug)
                        putExtra(PlayerActivity.EXTRA_TITLE, title.ifBlank { detail?.anime?.title.orEmpty() })
                        putExtra(PlayerActivity.EXTRA_SERIES_URL, detail?.anime?.url.orEmpty())
                        putExtra(PlayerActivity.EXTRA_POSTER, poster.ifBlank { detail?.anime?.posterUrl.orEmpty() })
                    })
                }
            }
        }

        /** "Xoá khỏi Xem tiếp": forget this series so onResume does not send it back to the page. */
        @JavascriptInterface
        fun removeHistory(slug: String) {
            if (!AniApi.SLUG.matches(slug)) return
            WatchHistory.remove(this@MainActivity, slug)
        }
    }

    override fun onResume() {
        super.onResume()
        webView.resumeTimers()
        webView.onResume()
        // The native player records what was watched; give the page the same "Xem tiếp" row and progress.
        val list = JSONArray()
        WatchHistory.recent(this).forEach {
            list.put(JSONObject().put("slug", it.anime.slug).put("title", it.anime.title).put("poster", it.anime.posterUrl)
                .put("episode", it.episode).put("pos", it.position).put("dur", it.duration).put("at", it.updatedAt))
        }
        webView.evaluateJavascript("window.aniBoltHistory&&aniBoltHistory($list)", null)
    }

    override fun onPause() {
        webView.onPause()
        webView.pauseTimers()
        super.onPause()
    }

    override fun onDestroy() {
        worker.shutdownNow()
        webView.loadUrl("about:blank")
        webView.destroy()
        if (isFinishing) AniServer.stop()
        super.onDestroy()
    }

    // The WebView consumes OK on a keyboard-less (inputmode=none) field without telling the page, so announce it first.
    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0 &&
            (event.keyCode == KeyEvent.KEYCODE_DPAD_CENTER || event.keyCode == KeyEvent.KEYCODE_ENTER)
        ) webView.evaluateJavascript("window.aniBoltOk&&aniBoltOk()", null)
        return super.dispatchKeyEvent(event)
    }

    // Back (and channel keys) go to the page, which decides where they lead, as in CineBolt.
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val js = when (keyCode) {
            KeyEvent.KEYCODE_BACK -> "Escape"
            KeyEvent.KEYCODE_CHANNEL_UP -> "ChannelUp"
            KeyEvent.KEYCODE_CHANNEL_DOWN -> "ChannelDown"
            else -> return super.onKeyDown(keyCode, event)
        }
        webView.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:'$js',bubbles:true}))", null)
        return true
    }
}
