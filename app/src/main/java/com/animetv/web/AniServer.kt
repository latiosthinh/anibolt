package com.animetv.web

import fi.iki.elonen.NanoHTTPD
import org.json.JSONObject
import java.net.InetAddress
import java.net.ServerSocket

/** The screens' backend on 127.0.0.1 (a port next to CineBolt's, so both apps can run on one TV). */
class AniServer private constructor(port: Int, private val api: AniApi) : NanoHTTPD("127.0.0.1", port) {

    val baseUrl: String get() = "http://127.0.0.1:$listeningPort"

    private fun json(body: String, status: Response.IStatus = Response.Status.OK): Response =
        newFixedLengthResponse(status, "application/json; charset=utf-8", body).apply {
            addHeader("Cache-Control", "no-cache")
            addHeader("Access-Control-Allow-Origin", "*")
        }

    override fun serve(session: IHTTPSession): Response {
        if (session.method == Method.OPTIONS) return json("", Response.Status.NO_CONTENT)
        val parts = session.uri.removePrefix("/").removeSuffix(".json").split('/')
        return try {
            when {
                parts.size >= 3 && parts[0] == "catalog" ->
                    json(api.catalog(parts[2], parts.drop(3).joinToString("/").ifBlank { null }).toString())
                parts.size == 3 && parts[0] == "meta" -> json(api.meta(parts[2]).toString())
                else -> json("{\"err\":\"not found\"}", Response.Status.NOT_FOUND)
            }
        } catch (e: IllegalArgumentException) {
            json(JSONObject().put("err", e.message).toString(), Response.Status.BAD_REQUEST)
        } catch (e: Exception) {
            // The provider failed or is unreachable: the screens show their own "Thử lại".
            json(JSONObject().put("err", "provider").toString(), Response.Status.lookup(502) ?: Response.Status.INTERNAL_ERROR)
        }
    }

    companion object {
        const val DEFAULT_PORT = 7002
        @Volatile private var instance: AniServer? = null

        val url: String get() = instance?.baseUrl ?: "http://127.0.0.1:$DEFAULT_PORT"

        @Synchronized
        fun start(api: AniApi = AniApi()): AniServer {
            instance?.takeIf { it.isAlive }?.let { return it }
            val port = (DEFAULT_PORT..DEFAULT_PORT + 10).firstOrNull(::isFree) ?: DEFAULT_PORT
            return AniServer(port, api).also { it.start(SOCKET_READ_TIMEOUT, false); instance = it }
        }

        @Synchronized
        fun stop() {
            instance?.stop()
            instance = null
        }

        private fun isFree(port: Int) =
            runCatching { ServerSocket(port, 1, InetAddress.getByName("127.0.0.1")).use { true } }.getOrDefault(false)
    }
}
