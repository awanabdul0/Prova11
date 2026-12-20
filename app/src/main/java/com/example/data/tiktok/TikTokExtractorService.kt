package com.example.data.tiktok

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

sealed interface TikTokLinkResult {
    data class MetadataFound(
        val url: String,
        val title: String,
        val authorName: String,
        val thumbnailUrl: String?
    ) : TikTokLinkResult

    data class FallbackNeeded(
        val url: String,
        val reason: String
    ) : TikTokLinkResult
}

/**
 * Tenta di leggere i metadati pubblici di un video TikTok tramite l'endpoint oEmbed ufficiale.
 * Se il link è privato, bloccato o non leggibile direttamente, restituisce FallbackNeeded.
 */
class TikTokExtractorService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun isLikelyTikTokUrl(raw: String): Boolean {
        val lower = raw.trim().lowercase()
        return lower.startsWith("http") &&
            (lower.contains("tiktok.com") || lower.contains("vm.tiktok.com") || lower.contains("vt.tiktok.com"))
    }

    fun extractFirstUrl(text: String): String? {
        val regex = Regex("https?://[^\\s]+")
        return regex.find(text)?.value?.trimEnd('.', ',', ';', ')')
    }

    suspend fun fetchMetadata(rawUrl: String): TikTokLinkResult = withContext(Dispatchers.IO) {
        val url = extractFirstUrl(rawUrl) ?: rawUrl.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return@withContext TikTokLinkResult.FallbackNeeded(
                url = rawUrl,
                reason = "Inserisci un URL completo (es. https://www.tiktok.com/...)."
            )
        }
        if (!isLikelyTikTokUrl(url)) {
            return@withContext TikTokLinkResult.FallbackNeeded(
                url = url,
                reason = "Il link non sembra provenire da TikTok. Usa il fallback rapido qui sotto con testo o screenshot."
            )
        }

        try {
            val encoded = URLEncoder.encode(url, StandardCharsets.UTF_8.name())
            val request = Request.Builder()
                .url("https://www.tiktok.com/oembed?url=$encoded")
                .header("User-Agent", "ForzaLabAndroid/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext TikTokLinkResult.FallbackNeeded(
                        url = url,
                        reason = "TikTok non ha reso leggibili i metadati di questo link (HTTP ${response.code}). Incolla la didascalia o carica uno screenshot qui sotto."
                    )
                }

                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    return@withContext TikTokLinkResult.FallbackNeeded(
                        url = url,
                        reason = "Risposta vuota da TikTok. Usa testo o screenshot per riconoscere l'esercizio."
                    )
                }

                val json = JSONObject(body)
                val title = json.optString("title").trim()
                val author = json.optString("author_name").trim()
                val thumb = json.optString("thumbnail_url").takeIf { it.isNotBlank() }

                if (title.isBlank()) {
                    return@withContext TikTokLinkResult.FallbackNeeded(
                        url = url,
                        reason = "Il video non contiene una descrizione leggibile. Incolla due note o carica uno screenshot del movimento."
                    )
                }

                TikTokLinkResult.MetadataFound(
                    url = url,
                    title = title,
                    authorName = author,
                    thumbnailUrl = thumb
                )
            }
        } catch (e: Exception) {
            TikTokLinkResult.FallbackNeeded(
                url = url,
                reason = "Impossibile raggiungere il link TikTok in questo momento. Usa subito il fallback con didascalia o screenshot."
            )
        }
    }
}
