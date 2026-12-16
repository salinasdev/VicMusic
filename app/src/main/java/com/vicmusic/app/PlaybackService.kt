package com.vicmusic.app

import kotlinx.coroutines.*
import android.app.PendingIntent
import android.content.Intent
import android.content.Context
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.LibraryResult
import com.google.common.util.concurrent.Futures
import com.google.common.collect.ImmutableList

@UnstableApi
class PlaybackService:MediaLibraryService(){
    private var preload: TravelPreload?=null
    private var session:MediaLibrarySession?=null
    private var equalizer:android.media.audiofx.Equalizer?=null
    private val radioScope=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
    override fun onCreate(){
        super.onCreate()
        val prefs=getSharedPreferences("vicmusic",Context.MODE_PRIVATE)
        val travel=TravelPreload(this); preload=travel
        val factory=ResolvingDataSource.Factory(DefaultDataSource.Factory(this)){ spec ->
            if(spec.uri.scheme!="vicmusic") spec else {
                val id=spec.uri.lastPathSegment ?: throw java.io.IOException("Identificador no válido")
                val quality=prefs.getString("quality","Alta").orEmpty()
                spec.withUri(travel.ready(id,quality) ?: android.net.Uri.parse(Sources.resolve(id,prefs.getString("endpoint","").orEmpty(),quality)))
            }
        }
        val player=ExoPlayer.Builder(this).setLoadControl(androidx.media3.exoplayer.DefaultLoadControl.Builder().setBufferDurationsMs(60000,180000,2500,5000).setPrioritizeTimeOverSizeThresholds(true).build()).setMediaSourceFactory(DefaultMediaSourceFactory(factory)).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(),true)
            setHandleAudioBecomingNoisy(true); setWakeMode(C.WAKE_MODE_LOCAL)
        }
        radioScope.launch {
            var last=android.os.SystemClock.elapsedRealtime()
            var lastId=""
            var accumulated=0L
            var retry=0
            var failedId=""
            var nextRetry=0L
            while(isActive){
                delay(1000)
                val now=android.os.SystemClock.elapsedRealtime()
                val t=player.currentMediaItem?.let{track(it)}
                if(t?.id!=lastId){lastId=t?.id.orEmpty();accumulated=0}
                if(player.isPlaying && t!=null && !t.id.startsWith("podcast:")){accumulated+=(now-last).coerceIn(0,1500);if(accumulated>=5000){record(prefs,t,accumulated);accumulated=0}}
                last=now
                if(player.playerError==null){if(player.isPlaying){retry=0;failedId=""};continue}
                if(!player.playWhenReady || t==null)continue
                if(failedId!=t.id){failedId=t.id;retry=0;nextRetry=now+2000}
                val cm=getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
                val online=cm.activeNetwork?.let{cm.getNetworkCapabilities(it)?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)}==true
                if(!online && !t.id.startsWith("local:"))continue
                if(now<nextRetry)continue
                if(retry<3){retry++;nextRetry=now+retry*5000;player.prepare()}
                else if(!t.id.startsWith("podcast:") && player.hasNextMediaItem()){player.seekToNextMediaItem();player.prepare();retry=0;failedId=""}
                else {player.pause()}
            }
        }
        val podcasts=PodcastStore(this)
        fun savePodcast(p:Player){val id=p.currentMediaItem?.mediaId ?: return;if(id.startsWith("podcast:") && p.playbackState!=Player.STATE_IDLE)podcasts.save(id,p.currentPosition,p.duration,p.playbackState==Player.STATE_ENDED)}
        player.addListener(object:Player.Listener{
            override fun onPositionDiscontinuity(oldPosition:Player.PositionInfo,newPosition:Player.PositionInfo,reason:Int){val old=oldPosition.mediaItem?.mediaId.orEmpty();val next=newPosition.mediaItem?.mediaId.orEmpty();if(old.startsWith("podcast:") && old!=next){podcasts.save(old,oldPosition.positionMs,0,reason==Player.DISCONTINUITY_REASON_AUTO_TRANSITION)} }
            override fun onIsPlayingChanged(isPlaying:Boolean){if(!isPlaying)savePodcast(player)}
            override fun onPlaybackStateChanged(playbackState:Int){if(playbackState==Player.STATE_ENDED)savePodcast(player)}
            override fun onMediaItemTransition(mediaItem:MediaItem?,reason:Int){if(mediaItem?.mediaId?.startsWith("podcast:")==true){prefs.edit().remove("radioToken").apply();if(reason==Player.MEDIA_ITEM_TRANSITION_REASON_AUTO){val pos=podcasts.position(mediaItem.mediaId);if(pos>0)player.seekTo(pos)}}else player.setPlaybackSpeed(1f)}
        })
        radioScope.launch {while(isActive){delay(5000);if(player.isPlaying)savePodcast(player)}}
        val intent=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        session=MediaLibrarySession.Builder(this,player,CarLibrary(this)).setSessionActivity(intent).build()
        radioScope.launch {
            while(isActive){
                delay(5000)
                if(!player.playWhenReady || player.mediaItemCount==0 || player.playbackState!=Player.STATE_READY)continue
                val timeline=player.currentTimeline
                var index=player.currentMediaItemIndex
                val ids=mutableListOf<String>()
                repeat(3){
                    if(index!=C.INDEX_UNSET){index=timeline.getNextWindowIndex(index,Player.REPEAT_MODE_OFF,player.shuffleModeEnabled)
                        if(index!=C.INDEX_UNSET)ids.add(player.getMediaItemAt(index).mediaId)}
                }
                val quality=prefs.getString("quality","Alta").orEmpty()
                val endpoint=prefs.getString("endpoint","").orEmpty()
                withContext(Dispatchers.IO){travel.prepare(ids,quality,endpoint)}
            }
        }
        player.addListener(object:Player.Listener{override fun onEvents(player:Player,events:Player.Events){MusicWidget.publish(this@PlaybackService,player)}})
        radioScope.launch {
            var sessionId=-1
            var eqKey=""
            while(isActive){
                delay(200)
                val deadline=prefs.getLong("sleepDeadline",0L)
                if(deadline>0 && android.os.SystemClock.elapsedRealtime()>=deadline){prefs.edit().remove("sleepDeadline").apply();player.pause()}
                if(player.audioSessionId!=sessionId){equalizer?.release();sessionId=player.audioSessionId;equalizer=if(sessionId>0)runCatching{android.media.audiofx.Equalizer(0,sessionId)}.getOrNull() else null;eqKey=""}
                val key=prefs.getString("eqPreset","Desactivado").orEmpty()
                if(key!=eqKey){eqKey=key;runCatching { equalizer?.let { eq ->
                    eq.enabled=key!="Desactivado"
                    val curve=when(key){"Rock"->listOf(4,2,-1,2,4);"Pop"->listOf(-1,2,4,2,-1);"Graves"->listOf(6,4,0,0,0);"Jazz"->listOf(3,1,0,2,3);else->listOf(0,0,0,0,0)}
                    for(i in 0 until eq.numberOfBands.toInt()){val v=curve[(i*4/(eq.numberOfBands.toInt()-1).coerceAtLeast(1))]*100;eq.setBandLevel(i.toShort(),v.coerceIn(eq.bandLevelRange[0].toInt(),eq.bandLevelRange[1].toInt()).toShort())}
                } } }
            }
        }
        radioScope.launch {
            var token=""
            val seen=mutableSetOf<String>()
            var retryAfter=0L
            while(isActive){
                delay(1500)
                val active=prefs.getString("radioToken", "").orEmpty()
                if(active!=token){token=active;seen.clear();retryAfter=0L}
                if(token.isEmpty() || !player.playWhenReady || player.mediaItemCount==0 || player.playerError!=null)continue
                if(player.repeatMode!=Player.REPEAT_MODE_OFF || player.shuffleModeEnabled)continue
                val remaining=player.mediaItemCount-player.currentMediaItemIndex-1
                if(remaining>3 || android.os.SystemClock.elapsedRealtime()<retryAfter)continue
                val seed=player.currentMediaItem?.let { track(it) } ?: continue
                if(seed.id.startsWith("local:") || seed.id.startsWith("podcast:"))continue
                val snapshot=(0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId }
                seen.addAll(snapshot)
                val batch=try { Sources.radio(seed,prefs.getString("endpoint", "").orEmpty(),seen.toSet()) } catch(e:CancellationException){throw e} catch(e:Exception){emptyList()}
                if(prefs.getString("radioToken", "")!=token || !player.playWhenReady || player.mediaItemCount==0)continue
                val now=(0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId }
                if(now!=snapshot)continue
                val fresh=batch.filter { it.id !in seen && it.id !in prefs.getStringSet("blockedTracks",emptySet()).orEmpty() }
                if(fresh.isEmpty()){retryAfter=android.os.SystemClock.elapsedRealtime()+30000;continue}
                val ended=player.playbackState==Player.STATE_ENDED
                val next=player.mediaItemCount
                player.addMediaItems(fresh.map { media(it) })
                seen.addAll(fresh.map { it.id })
                if(ended){player.seekTo(next,0L);player.prepare();player.play()}
            }
        }
    }
    override fun onGetSession(controllerInfo:MediaSession.ControllerInfo):MediaLibrarySession?=session
    override fun onDestroy(){getSharedPreferences("vicmusic",Context.MODE_PRIVATE).edit().remove("sleepDeadline").apply();radioScope.cancel();equalizer?.release();session?.let { it.player.let{p->if(p.currentMediaItem?.mediaId?.startsWith("podcast:")==true && p.playbackState!=Player.STATE_IDLE)PodcastStore(this).save(p.currentMediaItem!!.mediaId,p.currentPosition,p.duration,p.playbackState==Player.STATE_ENDED);p.release()};it.release() };session=null;preload?.close();preload=null;super.onDestroy()}
}
