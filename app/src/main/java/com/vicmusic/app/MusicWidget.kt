package com.vicmusic.app
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.*
import android.widget.RemoteViews
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import java.io.File
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.core.content.ContextCompat

class MusicWidget:AppWidgetProvider(){
    override fun onUpdate(context:Context,manager:AppWidgetManager,ids:IntArray){render(context)}
    override fun onReceive(context:Context,intent:Intent){super.onReceive(context,intent);val action=intent.action ?: return;if(action !in listOf("vic.prev","vic.play","vic.next"))return
        val pending=goAsync();val f=MediaController.Builder(context,SessionToken(context,ComponentName(context,PlaybackService::class.java))).buildAsync()
        f.addListener({try{val c=f.get();if(c.mediaItemCount==0){val p=context.getSharedPreferences("vicmusic",0);val q=decode(p.getString("lastQueue","[]").orEmpty());if(q.isNotEmpty())c.setMediaItems(q.map{media(it)},p.getInt("lastIndex",0).coerceIn(0,q.lastIndex),p.getLong("lastPosition",0))};when(action){"vic.prev"->c.seekToPrevious();"vic.next"->c.seekToNextMediaItem();else->if(c.isPlaying || c.playWhenReady)c.pause() else if(c.mediaItemCount>0){if(c.playbackState==Player.STATE_IDLE)c.prepare();if(c.playbackState==Player.STATE_ENDED)c.seekToDefaultPosition();c.play()}}}catch(_:Exception){}finally{MediaController.releaseFuture(f);pending.finish()}},ContextCompat.getMainExecutor(context))
    }
    companion object{
        private var requestedArt: String? = null
        private fun artwork(ctx:Context,uri:String){
            if(requestedArt==uri)return
            requestedArt=uri
            val file=File(ctx.cacheDir,"widget_art.png");file.delete()
            if(uri.isBlank())return
            ctx.imageLoader.enqueue(ImageRequest.Builder(ctx.applicationContext).data(uri).size(128,128).allowHardware(false).target(onSuccess={ drawable ->
                if(requestedArt==uri){runCatching{file.outputStream().use{drawable.toBitmap(128,128).compress(Bitmap.CompressFormat.PNG,100,it)}};render(ctx)}
            }).build())
        }
        fun publish(ctx:Context,p:Player){artwork(ctx,p.mediaMetadata.artworkUri?.toString().orEmpty());ctx.getSharedPreferences("widget",0).edit().putString("title",p.mediaMetadata.title?.toString() ?: "VicMusic").putString("artist",p.mediaMetadata.artist?.toString().orEmpty()).putBoolean("playing",p.playWhenReady && p.playbackState != Player.STATE_ENDED).apply();render(ctx)}
        fun render(ctx:Context){val p=ctx.getSharedPreferences("widget",0);val v=RemoteViews(ctx.packageName,R.layout.music_widget);val art=runCatching{BitmapFactory.decodeFile(File(ctx.cacheDir,"widget_art.png").absolutePath)}.getOrNull();if(art!=null)v.setImageViewBitmap(R.id.widget_art,art) else v.setImageViewResource(R.id.widget_art,R.drawable.logo);v.setTextViewText(R.id.widget_title,p.getString("title","VicMusic"));v.setTextViewText(R.id.widget_artist,p.getString("artist",""));v.setImageViewResource(R.id.widget_play,if(p.getBoolean("playing",false))R.drawable.widget_pause else R.drawable.widget_play);v.setContentDescription(R.id.widget_play,if(p.getBoolean("playing",false))"Pausar" else "Reproducir");listOf(R.id.widget_prev to "vic.prev",R.id.widget_play to "vic.play",R.id.widget_next to "vic.next").forEachIndexed{i,(id,a)->v.setOnClickPendingIntent(id,PendingIntent.getBroadcast(ctx,i,Intent(ctx,MusicWidget::class.java).setAction(a),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))};v.setOnClickPendingIntent(R.id.widget_info,PendingIntent.getActivity(ctx,10,Intent(ctx,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE));AppWidgetManager.getInstance(ctx).updateAppWidget(ComponentName(ctx,MusicWidget::class.java),v)}
    }
}
