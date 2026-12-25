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
data class CatalogPage(
    val cards: List<VideoCard>,
    val nextPageUrl: String?,
    val categories: List<Pair<String, String>>
)

object AdultSources {
    val all = listOf(
        VideoSource("xvideos", "XVideos", "https://www.xvideos.com/"),
        VideoSource("xnxx", "XNXX", "https://www.xnxx.com/"),
        VideoSource("redtube", "RedTube", "https://www.redtube.com/")
    )
}

/**
 * Reads only metadata and media URLs exposed in the public page response.
 * It does not execute site scripts, authenticate, decrypt, or bypass access controls.
 */
class HtmlCatalogProvider {
    fun load(source: VideoSource): List<VideoCard> = loadPage(source, source.home).cards

    fun loadPage(source: VideoSource, pageUrl: String): CatalogPage {
        val doc = Jsoup.connect(pageUrl)
            .userAgent(USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .timeout(22000)
            .followRedirects(true)
            .get()
        val next = doc.selectFirst("a[rel=next], .pagination a.next, a.next-page, a[aria-label*=Next], a[title*=Next]")
            ?.absUrl("href")?.takeIf { it.startsWith("https://") && it != pageUrl }
            ?: doc.select("a[href]").firstOrNull { a ->
                val text = a.text().trim().lowercase()
                (text == "next" || text == ">" || text == "»" || text == "suivant") &&
                    a.absUrl("href").startsWith("https://")
            }?.absUrl("href")?.takeIf { it != pageUrl }
        val categories = doc.select("a[href]").mapNotNull { a ->
            val label = a.text().trim()
            val href = a.absUrl("href")
            val path = runCatching { URI(href).path.orEmpty() }.getOrDefault("")
            if (label.isNotBlank() && href.startsWith("https://") &&
                URI(source.home).host == URI(href).host &&
                (path.contains("/tags/") || path.contains("/categories/") || a.hasClass("tag"))
            ) label.take(28) to href else null
        }.distinctBy { it.second }.take(30)
        return CatalogPage(cards(source, doc), next, categories)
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

        // Do not inspect serialized player configuration or scrape arbitrary URLs.
        // Only standard public media elements, Open Graph/Twitter metadata and JSON-LD above are accepted.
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
            // Prefer real lazy-loaded poster attributes over placeholder src pixels.
            // XVideos commonly places the thumbnail in data-src/data-original or data-thumb.
            listOf(
                "data-src", "data-original", "data-thumb", "data-original-src",
                "data-lazy-src", "data-lazy", "src", "data-srcset"
            ).forEach { attribute ->
                val raw = img.attr(attribute).trim()
                if (raw.isNotBlank()) posterCandidates.add(raw)
            }
            // Responsive posters may be attached to img, picture/source, or an ancestor.
            listOf(
                img.attr("srcset"),
                a.selectFirst("source[srcset]")?.attr("srcset").orEmpty(),
                a.selectFirst("picture source[data-srcset]")?.attr("data-srcset").orEmpty(),
                img.attr("data-srcset")
            )
                .filter { it.isNotBlank() }
                .forEach { srcset ->
                    srcset.split(",").forEach { candidate ->
                        candidate.trim().substringBefore(" ").takeIf { it.isNotBlank() }
                            ?.let(posterCandidates::add)
                    }
                }
            val poster = posterCandidates.asSequence()
                .flatMap { raw ->
                    val value = raw.substringBefore(",").trim().substringBefore(" ").trim()
                    sequenceOf(value, value.replace("&amp;", "&"))
                }
                .mapNotNull { raw ->
                    runCatching {
                        val normalized = if (raw.startsWith("//")) "https:$raw" else raw
                        URI(source.home).resolve(normalized).toString()
                    }.getOrNull()
                }
                .firstOrNull {
                    (it.startsWith("https://") || it.startsWith("http://")) &&
                        !it.contains("data:image", ignoreCase = true)
                }
                .orEmpty()
            val title = a.attr("title").ifBlank { img.attr("alt") }
                .ifBlank { img.attr("aria-label") }.ifBlank { a.text() }
            if (!href.startsWith("https://") || poster.isBlank() || title.isBlank()) continue
            val sameHost = runCatching { URI(href).host == URI(source.home).host }.getOrDefault(false)
            if (!sameHost || href == source.home || href.contains("login") || href.contains("signup")) continue
            found.putIfAbsent(href, VideoCard(source.id, source.name, title.trim(), href, poster))
        }
        return found.values.toList()
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 10; Android TV) AppleWebKit/537.36 Chrome/120.0 Safari/537.36"
    }
}
