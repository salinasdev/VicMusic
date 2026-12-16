package com.vicmusic.app
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaSession
import androidx.media3.session.LibraryResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import org.json.JSONObject

@androidx.media3.common.util.UnstableApi
internal class CarLibrary(private val ctx:Context):MediaLibrarySession.Callback {
    private val p get()=ctx.getSharedPreferences("vicmusic",0)
    private fun lists()=JSONObject(p.getString("lists","{}").orEmpty())
    private fun folder(id:String,title:String)=MediaItem.Builder().setMediaId(id).setMediaMetadata(MediaMetadata.Builder().setTitle(title).setIsBrowsable(true).setIsPlayable(false).build()).build()
    private fun tracks(id:String):List<Track> = when(id){"fav"->decode(p.getString("favorites","[]").orEmpty());"recent"->decode(p.getString("history","[]").orEmpty());"local"->decode(p.getString("local","[]").orEmpty());else->if(id.startsWith("list:"))decode(lists().optJSONArray(id.removePrefix("list:"))?.toString() ?: "[]") else emptyList()}
    private fun playable(t:Track,parent:String)=media(t).buildUpon().setMediaId("car:$parent|${t.id}").setMediaMetadata(media(t).mediaMetadata.buildUpon().setIsBrowsable(false).setIsPlayable(true).build()).build()
    private fun children(id:String):List<MediaItem> = when(id){"root"->listOf(folder("fav","Favoritos"),folder("recent","Recientes"),folder("local","Archivos locales"),folder("lists","Listas"),folder("podcasts","Podcasts"));"podcasts"->PodcastStore(ctx).episodes().filter{e->PodcastStore(ctx).followed().any{it.feed==e.podcast.feed}}.map{PodcastStore(ctx).media(it)};"lists"->lists().keys().asSequence().map{folder("list:$it",it)}.toList();else->tracks(id).map{playable(it,id)}}
    override fun onGetLibraryRoot(session:MediaLibrarySession,browser:MediaSession.ControllerInfo,params:LibraryParams?)=Futures.immediateFuture(LibraryResult.ofItem(folder("root","VicMusic"),params))
    override fun onGetChildren(session:MediaLibrarySession,browser:MediaSession.ControllerInfo,parentId:String,page:Int,pageSize:Int,params:LibraryParams?)=Futures.immediateFuture(LibraryResult.ofItemList(children(parentId).drop((page.toLong()*pageSize).coerceIn(0,Int.MAX_VALUE.toLong()).toInt()).take(pageSize),params))
    private fun resolve(id:String):Track? {if(!id.startsWith("car:"))return null;val parts=id.removePrefix("car:").split('|',limit=2);return if(parts.size==2)tracks(parts[0]).firstOrNull{it.id==parts[1]} else null}
    override fun onGetItem(session:MediaLibrarySession,browser:MediaSession.ControllerInfo,mediaId:String)=Futures.immediateFuture(PodcastStore(ctx).episodes().firstOrNull{it.id==mediaId}?.let{LibraryResult.ofItem(PodcastStore(ctx).media(it),null)} ?: resolve(mediaId)?.let{LibraryResult.ofItem(playable(it,mediaId.removePrefix("car:").substringBefore('|')),null)} ?: LibraryResult.ofError(LibraryResult.RESULT_ERROR_BAD_VALUE))
    override fun onAddMediaItems(mediaSession:MediaSession,controller:MediaSession.ControllerInfo,mediaItems:MutableList<MediaItem>)=Futures.immediateFuture(resolveItems(mediaSession,controller,mediaItems))
    private fun resolveItems(mediaSession:MediaSession,controller:MediaSession.ControllerInfo,mediaItems:MutableList<MediaItem>):List<MediaItem>{val store=PodcastStore(ctx);val episodeMap=if(mediaItems.any{it.mediaId.startsWith("podcast:")})store.episodes().associateBy{it.id} else emptyMap();return mediaItems.mapNotNull{m->episodeMap[m.mediaId]?.let{PodcastStore(ctx).media(it)} ?: resolve(m.mediaId)?.let{media(it)} ?: m.takeIf{it.localConfiguration!=null && controller.packageName==ctx.packageName}}}
    override fun onSetMediaItems(mediaSession:MediaSession,controller:MediaSession.ControllerInfo,mediaItems:MutableList<MediaItem>,startIndex:Int,startPositionMs:Long):com.google.common.util.concurrent.ListenableFuture<MediaSession.MediaItemsWithStartPosition>{
        val first=mediaItems.firstOrNull();val episode=if(first?.mediaId?.startsWith("podcast:")==true)PodcastStore(ctx).episodes().firstOrNull{it.id==first.mediaId} else null;if(episode!=null && mediaItems.size==1 && controller.packageName!=ctx.packageName){val store=PodcastStore(ctx);p.edit().remove("radioToken").apply();return Futures.immediateFuture(MediaSession.MediaItemsWithStartPosition(listOf(store.media(episode)),0,store.position(episode.id)))};val t=first?.let{resolve(it.mediaId)}
        if(t!=null && mediaItems.size==1){val collection=tracks(first.mediaId.removePrefix("car:").substringBefore('|'));p.edit().remove("radioToken").apply();return Futures.immediateFuture(MediaSession.MediaItemsWithStartPosition(collection.map{media(it)},collection.indexOf(t).coerceAtLeast(0),0L))}
        return Futures.immediateFuture(MediaSession.MediaItemsWithStartPosition(resolveItems(mediaSession,controller,mediaItems),startIndex,startPositionMs))
    }
}
