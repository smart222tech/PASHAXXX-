package com.pvul.adulttv.data
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.net.URI

data class VideoCard(val sourceId:String,val sourceName:String,val title:String,val pageUrl:String,val posterUrl:String)
data class VideoSource(val id:String,val name:String,val home:String)
object AdultSources {
 val all=listOf(
  VideoSource("pornav","PornAv","https://pornav.net/"),
  VideoSource("xvideos","XVideos","https://www.xvideos.com/"),
  VideoSource("pornhub","Pornhub","https://www.pornhub.com/")
 )
}
class HtmlCatalogProvider {
 fun load(source:VideoSource):List<VideoCard> {
  val doc=Jsoup.connect(source.home).userAgent(USER_AGENT).timeout(18000).get()
  return cards(source,doc)
 }
 fun loadDetail(card:VideoCard):Pair<String,String?> {
  val doc=Jsoup.connect(card.pageUrl).userAgent(USER_AGENT).timeout(18000).get()
  val title=doc.selectFirst("meta[property=og:title]")?.attr("content")?.takeIf{it.isNotBlank()} ?: doc.title().ifBlank{card.title}
  val stream=sequenceOf(doc.selectFirst("video source[src]")?.absUrl("src"),doc.selectFirst("video[src]")?.absUrl("src"),doc.selectFirst("meta[property=og:video]")?.absUrl("content"),doc.selectFirst("meta[property=og:video:url]")?.absUrl("content"))
   .filterNotNull().firstOrNull{it.startsWith("https://") || it.startsWith("http://")}
  return title to stream
 }
 private fun cards(source:VideoSource,doc:Document):List<VideoCard> {
  val found=linkedMapOf<String,VideoCard>()
  for(a in doc.select("a[href]")) {
   val img=a.selectFirst("img") ?: continue
   val href=a.absUrl("href")
   val poster=img.absUrl("src").ifBlank{img.absUrl("data-src")}
   val title=a.attr("title").ifBlank{img.attr("alt")}.ifBlank{a.text()}
   if(!href.startsWith("https://") || poster.isBlank() || title.isBlank()) continue
   if(URI(href).host!=URI(source.home).host || href==source.home || href.contains("login") || href.contains("signup")) continue
   found.putIfAbsent(href,VideoCard(source.id,source.name,title.trim(),href,poster))
   if(found.size>=48) break
  }
  return found.values.toList()
 }
 companion object { private const val USER_AGENT="Mozilla/5.0 (Linux; Android 10; Android TV) AppleWebKit/537.36 Chrome/120.0 Safari/537.36" }
}