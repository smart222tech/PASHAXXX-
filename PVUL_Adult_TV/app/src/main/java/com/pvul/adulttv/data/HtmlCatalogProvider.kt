package com.pvul.adulttv.data

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.net.URI

data class VideoCard(
    val sourceId: String,
    val sourceName: String,
    val title: String,
    val pageUrl: String,
    val posterUrl: String
)

data class VideoSource(val id: String, val name: String, val home: String)

object AdultSources {
    val all = listOf(
        VideoSource("pornav", "PornAv", "https://pornav.net/"),
        VideoSource("xvideos", "XVideos", "https://www.xvideos.com/"),
        VideoSource("pornhub", "Pornhub", "https://www.pornhub.com/")
    )
}

/**
 * Reads only metadata and media URLs exposed in the public page response.
 * It does not execute site scripts, authenticate, decrypt, or bypass access controls.
 */
class HtmlCatalogProvider {
    fun load(source: VideoSource): List<VideoCard> {
        val doc = Jsoup.connect(source.home)
            .userAgent(USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .timeout(22000)
            .followRedirects(true)
            .get()
        return cards(source, doc)
    }

    fun loadDetail(card: VideoCard): Pair<String, String?> {
        val response = Jsoup.connect(card.pageUrl)
            .userAgent(USER_AGENT)
            .header("Referer", card.pageUrl)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .timeout(22000)
            .followRedirects(true)
            .execute()
        val doc = response.parse()
        val title = doc.selectFirst("meta[property=og:title]")?.attr("content")
            ?.takeIf { it.isNotBlank() } ?: doc.title().ifBlank { card.title }

        val candidates = linkedSetOf<String>()
        fun add(raw: String?) {
            if (raw.isNullOrBlank()) return
            val decoded = decode(raw.trim().trim('"', '\''))
            val absolute = runCatching { URI(card.pageUrl).resolve(decoded).toString() }.getOrNull() ?: decoded
            if (isDirectMedia(absolute)) candidates.add(absolute)
        }

        // Standard HTML media elements and Open Graph metadata.
        doc.select("video[src], video source[src], video source[data-src]").forEach {
            add(it.attr("src").ifBlank { it.attr("data-src") }.let { value ->
                if (value.startsWith("http")) value else it.absUrl("src").ifBlank { value }
            })
        }
        listOf(
            "meta[property=og:video]",
            "meta[property=og:video:url]",
            "meta[name=twitter:player:stream]"
        ).forEach { selector -> add(doc.selectFirst(selector)?.attr("content")) }

        // JSON-LD contentUrl is a public, structured media declaration.
        doc.select("script[type=application/ld+json]").forEach { script ->
            val json = script.data().ifBlank { script.html() }
            Regex("""["']contentUrl["']\s*:\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                .findAll(json).forEach { add(it.groupValues[1]) }
        }

        // Some pages serialize a public MP4/HLS URL into inline player configuration.
        // Match only explicit media file extensions, not arbitrary URLs or DRM manifests.
        val html = response.body()
        val searchableHtml = html.replace("\\/", "/")
        val mediaPattern = Regex(
            """(?i)["'](?:file|src|url|contentUrl|videoUrl|hls|mp4)["']\s*:\s*["']((?:https?://|/)[^"'\s<>]+?\.(?:mp4|m3u8)(?:\?[^"'\s<>]*)?)["']"""
        )
        mediaPattern.findAll(searchableHtml).take(30).forEach { match ->
            add(match.groupValues[1].replace("&amp;", "&"))
        }

        // A final extension scan handles plain URL strings in the initial HTML payload.
        Regex("""(?i)(https?://[^"'\s<>]+?\.(?:mp4|m3u8)(?:\?[^"'\s<>]*)?)""")
            .findAll(searchableHtml).take(30).forEach { match ->
                add(match.groupValues[1].replace("&amp;", "&"))
            }

        return title to candidates.firstOrNull()
    }

    private fun isDirectMedia(url: String): Boolean {
        if (!url.startsWith("https://") && !url.startsWith("http://")) return false
        val path = runCatching { URI(url).path.lowercase() }.getOrDefault("")
        return path.endsWith(".mp4") || path.endsWith(".m3u8")
    }

    private fun decode(value: String): String =
        value.replace("\\/", "/").replace("&amp;", "&")

    private fun cards(source: VideoSource, doc: Document): List<VideoCard> {
        val found = linkedMapOf<String, VideoCard>()
        for (a in doc.select("a[href]")) {
            val img = a.selectFirst("img") ?: continue
            val href = a.absUrl("href")
            val posterCandidates = mutableListOf<String>()
            listOf("src", "data-src", "data-original", "data-lazy-src", "data-thumb", "data-original-src")
                .forEach { attribute ->
                    val raw = img.attr(attribute).trim()
                    if (raw.isNotBlank()) posterCandidates.add(raw)
                }
            // Responsive images often keep the real poster only in srcset or a picture/source node.
            listOf(img.attr("srcset"), a.selectFirst("source[srcset]")?.attr("srcset").orEmpty())
                .filter { it.isNotBlank() }
                .forEach { srcset ->
                    srcset.split(",").forEach { candidate ->
                        candidate.trim().substringBefore(" ").takeIf { it.isNotBlank() }
                            ?.let(posterCandidates::add)
                    }
                }
            val poster = posterCandidates.asSequence()
                .mapNotNull { raw ->
                    runCatching { URI(source.home).resolve(raw).toString() }.getOrNull()
                }
                .firstOrNull { it.startsWith("https://") || it.startsWith("http://") }
                .orEmpty()
            val title = a.attr("title").ifBlank { img.attr("alt") }
                .ifBlank { img.attr("aria-label") }.ifBlank { a.text() }
            if (!href.startsWith("https://") || poster.isBlank() || title.isBlank()) continue
            val sameHost = runCatching { URI(href).host == URI(source.home).host }.getOrDefault(false)
            if (!sameHost || href == source.home || href.contains("login") || href.contains("signup")) continue
            found.putIfAbsent(href, VideoCard(source.id, source.name, title.trim(), href, poster))
            if (found.size >= 48) break
        }
        return found.values.toList()
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 10; Android TV) AppleWebKit/537.36 Chrome/120.0 Safari/537.36"
    }
}
