package com.animetv

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.animetv.model.Anime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.lang.reflect.Proxy

class WatchHistoryTest {
    @Test fun removeDropsOnlyThatSlug() {
        val store = LinkedHashMap<String, String>()
        val cl = Context::class.java.classLoader
        val editor = Proxy.newProxyInstance(cl, arrayOf(SharedPreferences.Editor::class.java)) { self, m, a ->
            when (m.name) {
                "putString" -> { store[a[0] as String] = a[1] as String; self }
                "remove" -> { store.remove(a[0] as String); self }
                "clear" -> { store.clear(); self }
                "commit" -> true
                else -> self
            }
        } as SharedPreferences.Editor
        val prefs = Proxy.newProxyInstance(cl, arrayOf(SharedPreferences::class.java)) { _, m, a ->
            when (m.name) {
                "edit" -> editor
                "getString" -> store[a[0] as String] ?: a[1]
                "getAll" -> LinkedHashMap(store)
                else -> null
            }
        } as SharedPreferences
        val context = object : ContextWrapper(null) {
            override fun getSharedPreferences(name: String?, mode: Int) = prefs
        }

        WatchHistory.record(context, Anime("Mộ Thần", "mu-than", "u1", "p1"), 12)
        WatchHistory.record(context, Anime("Tiên Nghịch", "tien-nghich", "u2", "p2"), 3)

        WatchHistory.remove(context, "mu-than")
        assertNull(WatchHistory.get(context, "mu-than"))
        assertEquals(3, WatchHistory.get(context, "tien-nghich")?.episode)
        assertNotNull(WatchHistory.get(context, "tien-nghich"))
        assertEquals(listOf("tien-nghich"), WatchHistory.recent(context).map { it.anime.slug })

        WatchHistory.remove(context, "khong-ton-tai")
        assertEquals(1, WatchHistory.recent(context).size)
    }
}
