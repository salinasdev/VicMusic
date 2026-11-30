package com.vicmusic.app

import android.content.SharedPreferences
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.media3.common.Player
import org.json.JSONObject
import kotlinx.coroutines.delay
import coil.compose.AsyncImage

internal fun cleanTitle(s:String)=s.replace(Regex("(?i)\\s*[\\[(](official (music )?video|official audio|lyrics|hd|4k|remastered[^)\\]]*)[\\])]"), "").trim()
internal fun stats(p:SharedPreferences)=runCatching { JSONObject(p.getString("replay","{}") ?: "{}") }.getOrDefault(JSONObject())
internal fun record(p:SharedPreferences,t:Track,ms:Long){
    val all=stats(p); val row=all.optJSONObject(t.id) ?: t.json(); row.put("ms",row.optLong("ms")+ms); all.put(t.id,row);p.edit().putString("replay",all.toString()).apply()
}
internal fun ranked(p:SharedPreferences):List<Pair<Track,Long>> {val j=stats(p);return j.keys().asSequence().mapNotNull { k->runCatching { val r=j.getJSONObject(k);Track.from(r) to r.optLong("ms") }.getOrNull() }.sortedByDescending{it.second}.toList()}
@Composable internal fun ReplayDialog(p:SharedPreferences,close:()->Unit){val rows=remember{ranked(p)};AlertDialog(onDismissRequest=close,title={Text("VicMusic Replay")},text={LazyColumn(Modifier.heightIn(max=450.dp)){item{Text("${rows.sumOf{it.second}/60000} minutos escuchados");Text("${rows.size} canciones distintas");Text("Artistas más escuchados",style=MaterialTheme.typography.titleMedium)};items(rows.groupBy{it.first.artist}.map{it.key to it.value.sumOf{r->r.second}}.sortedByDescending{it.second}.take(10)){Text("${it.first} · ${it.second/60000} min")};item{Text("Canciones más escuchadas",style=MaterialTheme.typography.titleMedium)};items(rows.take(20)){Text("${it.first.title} · ${it.second/60000} min")}}},confirmButton={TextButton(onClick=close){Text("Cerrar")}})}
@Composable internal fun DriveScreen(p:Player,close:()->Unit,favorites:()->Unit,radio:()->Unit){var tick by remember{mutableIntStateOf(0)};LaunchedEffect(p){while(true){delay(500);tick++}};val t=remember(tick){p.currentMediaItem?.let{track(it)}};Column(Modifier.fillMaxSize().padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceEvenly){TextButton(onClick=close){Text("Salir del modo conducción")};AsyncImage(t?.image,null,Modifier.size(120.dp));Text(t?.title.orEmpty(),maxLines=2,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.headlineSmall);Text(t?.artist.orEmpty(),maxLines=1);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={p.seekToPrevious()},modifier=Modifier.weight(1f).height(72.dp)){Text("⏮")};Button(onClick={if(p.playWhenReady)p.pause() else {if(p.playbackState==Player.STATE_IDLE)p.prepare();p.play()}},modifier=Modifier.weight(1f).height(72.dp)){Text(if(remember(tick){p.playWhenReady})"Ⅱ" else "▶")};Button(onClick={p.seekToNextMediaItem()},modifier=Modifier.weight(1f).height(72.dp)){Text("⏭")}};Row{Button(onClick=favorites){Text("Favoritos")};TextButton(onClick=radio){Text("Radio")}};Text("Configura antes de iniciar la marcha")}}
