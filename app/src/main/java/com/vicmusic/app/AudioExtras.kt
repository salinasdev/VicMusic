package com.vicmusic.app

import android.content.SharedPreferences
import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import kotlinx.coroutines.*
import org.json.JSONArray
import java.net.URL
import java.net.URLEncoder

@Composable internal fun AudioSettings(prefs:SharedPreferences,close:()->Unit){
    var quality by remember { mutableStateOf(prefs.getString("quality","Alta").orEmpty()) }
    var preset by remember { mutableStateOf(prefs.getString("eqPreset","Desactivado").orEmpty()) }
    var deadline by remember { mutableLongStateOf(prefs.getLong("sleepDeadline",0L)) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(Unit){while(true){now=SystemClock.elapsedRealtime();deadline=prefs.getLong("sleepDeadline",0L);delay(1000)}}
    AlertDialog(onDismissRequest=close,title={Text("Audio y temporizador")},text={LazyColumn(Modifier.heightIn(max=450.dp)){
        item { Text("Calidad de audio (siguiente carga)"); listOf("Baja","Media","Alta").forEach { q -> Row {RadioButton(selected=quality==q,onClick={quality=q;prefs.edit().putString("quality",q).apply()});Text(q,Modifier.padding(top=14.dp))} } }
        item { Text("Ecualizador · según compatibilidad del dispositivo");listOf("Desactivado","Plano","Rock","Pop","Jazz","Graves").forEach { q -> Row {RadioButton(selected=preset==q,onClick={preset=q;prefs.edit().putString("eqPreset",q).apply()});Text(q,Modifier.padding(top=14.dp))} } }
        item { Text("Temporizador de apagado");if(deadline>now)Text("Restan ${(deadline-now+59999)/60000} min");listOf(15,30,45,60,90).forEach { m -> TextButton(onClick={deadline=SystemClock.elapsedRealtime()+m*60000L;prefs.edit().putLong("sleepDeadline",deadline).apply()}){Text("$m minutos")} };TextButton(onClick={deadline=0;prefs.edit().remove("sleepDeadline").apply()}){Text("Cancelar temporizador")} }
    }},confirmButton={TextButton(onClick=close){Text("Cerrar")}})
}
private data class LyricLine(val ms:Long,val text:String)
private suspend fun lyricsFor(t:Track,duration:Long):Pair<List<LyricLine>,String> = withContext(Dispatchers.IO){
    val q=URLEncoder.encode(t.title+" "+t.artist,"UTF-8")
    val c=URL("https://lrclib.net/api/search?q=$q").openConnection() as java.net.HttpURLConnection
    try {c.connectTimeout=10000;c.readTimeout=15000;c.setRequestProperty("User-Agent","VicMusic/1.6")
        val a=JSONArray(c.inputStream.bufferedReader().use{it.readText()})
        val candidates=(0 until a.length()).map{a.getJSONObject(it)}.filter{!it.optBoolean("instrumental")}
        val best=candidates.minByOrNull { kotlin.math.abs(it.optDouble("duration",0.0)-duration/1000.0) } ?: return@withContext emptyList<LyricLine>() to "No se encontraron letras"
        if(duration>0 && kotlin.math.abs(best.optDouble("duration",0.0)-duration/1000.0)>15) return@withContext emptyList<LyricLine>() to "No se encontró una versión coincidente"
        val re=Regex("\\[(\\d+):(\\d+)(?:[.:](\\d+))?\\]")
        val lines=best.optString("syncedLyrics","").lineSequence().flatMap { line -> re.findAll(line).map { m -> LyricLine(m.groupValues[1].toLong()*60000+m.groupValues[2].toLong()*1000+m.groupValues[3].padEnd(3,'0').take(3).toLong(),line.replace(re,"").trim()) } }.sortedBy{it.ms}.toList()
        lines to best.optString("plainLyrics","No hay letra sincronizada disponible")
    } finally {c.disconnect()}
}
@Composable internal fun LyricsDialog(t:Track,p:Player,close:()->Unit){
    var lines by remember(t.id){mutableStateOf(emptyList<LyricLine>())};var plain by remember(t.id){mutableStateOf("Buscando letras…")};var pos by remember {mutableLongStateOf(p.currentPosition)}
    val state=rememberLazyListState()
    LaunchedEffect(t.id){try{val result=lyricsFor(t,p.duration);lines=result.first;plain=result.second}catch(e:CancellationException){throw e}catch(e:Exception){plain="No se pudieron cargar las letras"}}
    LaunchedEffect(p){while(true){pos=p.currentPosition;delay(250)}}
    val active=lines.indexOfLast{it.ms<=pos}
    LaunchedEffect(t.id,active){if(active>=0)state.animateScrollToItem(active)}
    AlertDialog(onDismissRequest=close,title={Text(t.title)},text={LazyColumn(state=state,modifier=Modifier.heightIn(max=420.dp)){if(lines.isEmpty())item{Text(plain)} else itemsIndexed(lines){i,l->Text(l.text,Modifier.fillMaxWidth().clickable{p.seekTo(l.ms)}.padding(vertical=10.dp),color=if(i==active)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)} }},confirmButton={TextButton(onClick=close){Text("Cerrar")}})
}
