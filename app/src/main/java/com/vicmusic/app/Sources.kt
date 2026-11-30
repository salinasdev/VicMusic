package com.vicmusic.app

import kotlinx.coroutines.*
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.downloader.*
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object Sources {
    private val http=OkHttpClient.Builder().connectTimeout(12,TimeUnit.SECONDS).readTimeout(20,TimeUnit.SECONDS).build()
    private val initialized by lazy { NewPipe.init(object:Downloader(){
        override fun execute(request:Request):Response {
            val method=request.httpMethod()
            val body=request.dataToSend()?.toRequestBody() ?: if(method=="POST" || method=="PUT") ByteArray(0).toRequestBody() else null
            val b=okhttp3.Request.Builder().url(request.url()).method(method,body)
            request.headers().forEach { (k,vs)->vs.forEach { b.addHeader(k,it) } }
            return http.newCall(b.build()).execute().use { r -> Response(r.code,r.message,r.headers.toMultimap(),r.body?.string().orEmpty(),r.request.url.toString()) }
        }
    }); true }
    private fun directSearch(q:String, soundcloud:Boolean):List<Track>{
        check(initialized)
        val service=if(soundcloud) ServiceList.SoundCloud else ServiceList.YouTube
        val extractor=service.getSearchExtractor(q); extractor.fetchPage()
        return extractor.initialPage.items.filterIsInstance<StreamInfoItem>().map { item ->
            val id=if(soundcloud) "sc:${item.url}" else service.streamLHFactory.getId(item.url)
            Track(id,item.name,item.uploaderName.orEmpty(),item.thumbnails.firstOrNull()?.url.orEmpty(),item.duration)
        }
    }
    suspend fun search(q:String,endpoint:String):List<Track> = supervisorScope {
        val yt=async(Dispatchers.IO){runCatching { directSearch(q,false) }.getOrElse { e -> if(e is CancellationException)throw e; if(endpoint.isNotBlank())pipedSearch(q,endpoint) else emptyList() }}
        val sc=async(Dispatchers.IO){runCatching { directSearch(q,true) }.getOrElse { if(it is CancellationException)throw it; emptyList() }}
        val results=yt.await()+sc.await(); if(results.isEmpty()) error("Sin resultados disponibles. Comprueba la conexión o prueba otra búsqueda.")
        results.distinctBy { it.id }
    }
    suspend fun radio(seed:Track, endpoint:String, excluded:Set<String>):List<Track> = withContext(Dispatchers.IO) {
        val related = try {
            check(initialized)
            val sc=seed.id.startsWith("sc:")
            val service=if(sc) ServiceList.SoundCloud else ServiceList.YouTube
            val url=if(sc) seed.id.removePrefix("sc:") else "https://www.youtube.com/watch?v=${seed.id}"
            StreamInfo.getInfo(url).relatedItems.filterIsInstance<StreamInfoItem>().mapNotNull { item ->
                runCatching { Track(if(sc) "sc:${item.url}" else service.streamLHFactory.getId(item.url),item.name,item.uploaderName.orEmpty(),item.thumbnails.firstOrNull()?.url.orEmpty(),item.duration) }.getOrNull()
            }
        } catch(e:CancellationException){throw e} catch(e:Exception){emptyList()}
        val eligible=related.filter { MusicFilter.accept(it) }
        val fallback=if(eligible.count { it.id !in excluded }<8 && seed.artist.isNotBlank()) {
            try { search(seed.artist+" official audio",endpoint) } catch(e:CancellationException){throw e} catch(e:Exception){emptyList()}
        } else emptyList()
        (eligible+fallback).filter { MusicFilter.accept(it) && it.id !in excluded && it.id!=seed.id }.distinctBy { it.id }.take(20)
    }
    suspend fun validateMusic(t:Track):Track? = withContext(Dispatchers.IO) {
        if(!MusicFilter.titleAllowed(t.title)) return@withContext null
        if(t.durationSeconds>0) return@withContext t.takeIf { MusicFilter.accept(it) }
        if(t.id.startsWith("local:")) return@withContext null
        try {
            check(initialized)
            val url=if(t.id.startsWith("sc:")) t.id.removePrefix("sc:") else "https://www.youtube.com/watch?v=${t.id}"
            val info=StreamInfo.getInfo(url)
            t.copy(durationSeconds=info.duration).takeIf { MusicFilter.accept(it) && MusicFilter.titleAllowed(info.name) }
        } catch(e:CancellationException){throw e} catch(e:Exception){null}
    }
    suspend fun importPlaylist(url:String):Pair<String,List<Track>> = withContext(Dispatchers.IO){
        check(initialized)
        val uri=android.net.Uri.parse(url)
        require(uri.scheme=="https" && uri.host in listOf("www.youtube.com","youtube.com","music.youtube.com","m.youtube.com","youtu.be")) { "Introduce un enlace HTTPS de YouTube" }
        val id=uri.getQueryParameter("list") ?: error("Falta el identificador de lista")
        require(id.matches(Regex("[A-Za-z0-9_-]+")))
        val ex=ServiceList.YouTube.getPlaylistExtractor("https://www.youtube.com/playlist?list=$id")
        ex.fetchPage()
        var page=ex.initialPage
        val out=mutableListOf<Track>()
        repeat(10){
            out.addAll(page.items.filterIsInstance<StreamInfoItem>().mapNotNull { item->runCatching { Track(ServiceList.YouTube.streamLHFactory.getId(item.url),item.name,item.uploaderName.orEmpty(),item.thumbnails.firstOrNull()?.url.orEmpty(),item.duration) }.getOrNull() })
            if(!page.hasNextPage() || out.size>=500)return@withContext ex.name to out.distinctBy{it.id}.take(500)
            page=ex.getPage(page.nextPage)
        }
        ex.name to out.distinctBy{it.id}.take(500)
    }
    fun resolve(id:String,endpoint:String,quality:String="Alta"):String {
        try {
            check(initialized)
            val url=if(id.startsWith("sc:"))id.removePrefix("sc:") else "https://www.youtube.com/watch?v=$id"
            val streams=StreamInfo.getInfo(url).audioStreams.filter { it.isUrl && it.content.startsWith("https://") && it.deliveryMethod.name=="PROGRESSIVE_HTTP" } .sortedBy { it.averageBitrate }
            return (when(quality){"Baja"->streams.firstOrNull();"Media"->streams.getOrNull(streams.size/2);else->streams.lastOrNull()})?.content ?: error("Sin audio directo disponible")
        } catch(e:Exception){
            if(!id.startsWith("sc:") && endpoint.isNotBlank()) return runBlocking { pipedAudio(id,endpoint,quality) }
            throw java.io.IOException("No se pudo obtener audio: ${e.message}. Prueba otra canción o SoundCloud.",e)
        }
    }
}
