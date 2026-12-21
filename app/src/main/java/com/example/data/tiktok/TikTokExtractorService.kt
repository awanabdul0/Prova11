package com.example.data.tiktok

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

private const val TAG = "TikTokExtractor"
private const val MOBILE_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

sealed interface TikTokLinkResult {
    data class MetadataFound(
        val url: String,
        val title: String,
        val authorName: String,
        val thumbnailUrl: String?,
        val thumbnailBitmap: Bitmap? = null,
        val sourceMethod: String = "oEmbed"
    ) : TikTokLinkResult

    data class FallbackNeeded(
        val url: String,
        val reason: String,
        val thumbnailBitmap: Bitmap? = null
    ) : TikTokLinkResult
}

/**
 * Estrazione multi-stadio da link TikTok:
 * 1) Risolve link brevi (vm.tiktok.com / vt.tiktok.com / tiktok.com/t/...) e rimuove query di tracking.
 * 2) Interroga l'endpoint pubblico oEmbed di TikTok con l'URL canonico.
 * 3) Se oEmbed fallisce, prova a leggere i meta tag OpenGraph (og:title, og:description, og:image) dalla pagina.
 * 4) Scarica eventuale thumbnail per consentire a Gemini di vedere anche l'anteprima visiva.
 */
class TikTokExtractorService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun isLikelyTikTokUrl(raw: String): Boolean {
        val lower = raw.trim().lowercase()
        return lower.startsWith("http") &&
            (lower.contains("tiktok.com") || lower.contains("vm.tiktok.com") || lower.contains("vt.tiktok.com"))
    }

    fun extractFirstUrl(text: String): String? {
        val regex = Regex("https?://[^\\s]+")
        return regex.find(text)?.value?.trimEnd('.', ',', ';', ')', ']', '>')
    }

    suspend fun fetchMetadata(rawUrl: String): TikTokLinkResult = withContext(Dispatchers.IO) {
        val extracted = extractFirstUrl(rawUrl) ?: rawUrl.trim()
        if (!extracted.startsWith("http://") && !extracted.startsWith("https://")) {
            return@withContext TikTokLinkResult.FallbackNeeded(
                url = rawUrl,
                reason = "Inserisci un link valido (es. https://vm.tiktok.com/... o https://www.tiktok.com/@.../video/...)."
            )
        }
        if (!isLikelyTikTokUrl(extracted)) {
            return@withContext TikTokLinkResult.FallbackNeeded(
                url = extracted,
                reason = "Il link non sembra provenire da TikTok. Puoi comunque incollare il nome dell'esercizio o caricare uno screenshot."
            )
        }

        // Step 1: Resolve short URLs & clean tracking parameters
        val canonicalUrl = resolveCanonicalUrl(extracted)
        Log.d(TAG, "Resolved TikTok URL: $extracted -> $canonicalUrl")

        // Step 2: Try oEmbed with canonical URL (then original if different)
        val candidates = if (canonicalUrl != extracted) listOf(canonicalUrl, extracted) else listOf(canonicalUrl)
        var lastHttpCode: Int? = null
        for (candidate in candidates) {
            val oembed = tryOEmbed(candidate)
            if (oembed is TikTokLinkResult.MetadataFound) {
                return@withContext oembed
            }
            if (oembed is OEmbedFailure) {
                lastHttpCode = oembed.code
            }
        }

        // Step 3: Try HTML OpenGraph meta tags fallback
        val ogResult = tryOpenGraph(canonicalUrl)
        if (ogResult != null) {
            return@withContext ogResult
        }

        val detail = if (lastHttpCode != null) " (TikTok ha risposto HTTP $lastHttpCode)" else ""
        TikTokLinkResult.FallbackNeeded(
            url = canonicalUrl,
            reason = "TikTok ha bloccato la lettura diretta del link$detail. Fai uno screenshot del video e caricalo qui sotto, oppure scrivi il nome/didascalia dell'esercizio: Gemini compila tutta la scheda subito!"
        )
    }

    private fun resolveCanonicalUrl(url: String): String {
        val cleanOriginal = stripTrackingParams(url)
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", MOBILE_UA)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "it-IT,it;q=0.9,en-US;q=0.8,en;q=0.7")
                .build()
            client.newCall(req).execute().use { resp ->
                val finalUrl = resp.request.url.toString()
                if (finalUrl.contains("tiktok.com") && finalUrl.contains("/video/")) {
                    stripTrackingParams(finalUrl)
                } else {
                    cleanOriginal
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Redirect resolve failed for $url", e)
            cleanOriginal
        }
    }

    private fun stripTrackingParams(url: String): String {
        val noHash = url.substringBefore("#")
        return if (noHash.contains("/video/") || noHash.contains("/photo/")) {
            noHash.substringBefore("?")
        } else {
            noHash
        }
    }

    private class OEmbedFailure(val code: Int?) : Any()

    private fun tryOEmbed(url: String): Any {
        return try {
            val encoded = URLEncoder.encode(url, StandardCharsets.UTF_8.name())
            val req = Request.Builder()
                .url("https://www.tiktok.com/oembed?url=$encoded")
                .header("User-Agent", MOBILE_UA)
                .header("Accept", "application/json")
                .header("Referer", "https://www.tiktok.com/")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    Log.w(TAG, "oEmbed HTTP ${resp.code} for $url")
                    return OEmbedFailure(resp.code)
                }
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return OEmbedFailure(resp.code)

                val json = JSONObject(body)
                val title = json.optString("title").trim()
                val author = json.optString("author_name").trim()
                val thumbUrl = json.optString("thumbnail_url").takeIf { it.isNotBlank() }
                val thumbBitmap = thumbUrl?.let(::downloadThumbnail)

                if (title.isBlank() && thumbBitmap == null) return OEmbedFailure(resp.code)

                TikTokLinkResult.MetadataFound(
                    url = url,
                    title = title.ifBlank { "Video TikTok di ${author.ifBlank { "fitness" }}" },
                    authorName = author,
                    thumbnailUrl = thumbUrl,
                    thumbnailBitmap = thumbBitmap,
                    sourceMethod = "oEmbed TikTok"
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "oEmbed request failed for $url", e)
            OEmbedFailure(null)
        }
    }

    private fun tryOpenGraph(url: String): TikTokLinkResult.MetadataFound? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", MOBILE_UA)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "it-IT,it;q=0.9,en;q=0.8")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val html = resp.body?.string().orEmpty()
                if (html.isBlank()) return null

                val ogTitle = extractMetaContent(html, "og:title")
                val ogDesc = extractMetaContent(html, "og:description")
                    ?: extractMetaContent(html, "description")
                val ogImage = extractMetaContent(html, "og:image")

                val combinedTitle = listOfNotNull(ogTitle, ogDesc)
                    .map { it.trim() }
                    .filter { it.isNotBlank() && !it.equals("TikTok", ignoreCase = true) && !it.contains("Make Your Day", ignoreCase = true) }
                    .distinct()
                    .joinToString(" — ")

                val thumbBitmap = ogImage?.let(::downloadThumbnail)

                if (combinedTitle.isBlank() && thumbBitmap == null) return null

                TikTokLinkResult.MetadataFound(
                    url = url,
                    title = combinedTitle.ifBlank { "Video TikTok fitness" },
                    authorName = extractAuthorFromUrl(url),
                    thumbnailUrl = ogImage,
                    thumbnailBitmap = thumbBitmap,
                    sourceMethod = "Anteprima pagina TikTok"
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "OpenGraph fallback failed for $url", e)
            null
        }
    }

    private fun extractAuthorFromUrl(url: String): String {
        val match = Regex("/@([^/?#]+)").find(url)
        return match?.groupValues?.getOrNull(1).orEmpty()
    }

    private fun extractMetaContent(html: String, propertyName: String): String? {
        val escaped = Regex.escape(propertyName)
        val p1 = Regex(
            """<meta[^>]+(?:property|name)=["']$escaped["'][^>]+content=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        val p2 = Regex(
            """<meta[^>]+content=["']([^"']+)["'][^>]+(?:property|name)=["']$escaped["']""",
            RegexOption.IGNORE_CASE
        )
        val raw = p1.find(html)?.groupValues?.getOrNull(1)
            ?: p2.find(html)?.groupValues?.getOrNull(1)
            ?: return null
        return decodeHtmlEntities(raw)
    }

    private fun decodeHtmlEntities(text: String): String = text
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .trim()

    private fun downloadThumbnail(url: String): Bitmap? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", MOBILE_UA)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val bytes = resp.body?.bytes() ?: return null
                if (bytes.isEmpty()) return null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        } catch (_: Exception) {
            null
        }
    }
}
