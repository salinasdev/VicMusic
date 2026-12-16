@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
package com.vicmusic.app

import android.os.Bundle
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.text.style.TextOverflow
import androidx.media3.common.Player
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import kotlinx.coroutines.*
import org.json.*
import java.net.URL
import java.net.URLEncoder
import javax.net.ssl.HttpsURLConnection

private val Green = Color(0xFF42E89B)
data class Track(val id:String,val title:String,val artist:String,val image:String,val durationSeconds:Long = -1L) {
    fun json() = JSONObject().put("id",id).put("title",title).put("artist",artist).put("image",image).put("durationSeconds",durationSeconds)
    companion object { fun from(j:JSONObject)=Track(j.getString("id"),j.getString("title"),j.getString("artist"),j.optString("image"),j.optLong("durationSeconds",-1L)) }
}
internal fun decode(s:String):List<Track> = runCatching { val a=JSONArray(s); (0 until a.length()).map { Track.from(a.getJSONObject(it)) } }.getOrDefault(emptyList())
internal fun encode(t:List<Track>)=JSONArray().apply { t.forEach { put(it.json()) } }.toString()
private suspend fun request(endpoint:String,path:String):JSONObject = withContext(Dispatchers.IO) {
    val base=endpoint.trim().trimEnd('/')
    require(base.startsWith("https://")) { "Configura una instancia Piped HTTPS válida." }
    val c=URL(base+path).openConnection() as HttpsURLConnection
    try { c.connectTimeout=15000; c.readTimeout=20000
        if(c.responseCode!=200) error("La instancia respondió HTTP ${c.responseCode}.")
        JSONObject(c.inputStream.bufferedReader().use { it.readText() })
    } finally { c.disconnect() }
}
internal suspend fun pipedSearch(q:String,endpoint:String):List<Track> {
    val a=request(endpoint,"/search?q=${URLEncoder.encode(q,"UTF-8")}&filter=music_songs").getJSONArray("items")
    return (0 until a.length()).mapNotNull { i ->
        val j=a.getJSONObject(i); val id=Uri.parse(j.optString("url")).getQueryParameter("v")
        if(id.isNullOrBlank()) null else Track(id,j.optString("title"),j.optString("uploaderName"),j.optString("thumbnail"),j.optLong("duration",-1L))
    }.distinctBy { it.id }
}
internal suspend fun pipedAudio(id:String,endpoint:String,quality:String="Alta"):String {
    val a=request(endpoint,"/streams/${URLEncoder.encode(id,"UTF-8")}").getJSONArray("audioStreams")
    val streams=(0 until a.length()).map { a.getJSONObject(it) }
        .filter { it.optString("url").startsWith("https://") && !it.optBoolean("videoOnly") }
        .sortedBy { it.optInt("bitrate") }
    return (when(quality){"Baja"->streams.firstOrNull();"Media"->streams.getOrNull(streams.size/2);else->streams.lastOrNull()})?.getString("url") ?: error("No hay audio disponible en esta instancia.")
}
class MainActivity:ComponentActivity(){ override fun onCreate(savedInstanceState:Bundle?){ super.onCreate(savedInstanceState); setContent { VicTheme { MusicApp() } } } }
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun MusicApp(){
    val ctx=LocalContext.current
    val focus=LocalFocusManager.current
    val keyboard=LocalSoftwareKeyboardController.current
    val prefs=remember { ctx.getSharedPreferences("vicmusic",Context.MODE_PRIVATE) }
    var api by remember { mutableStateOf(prefs.getString("endpoint","") ?: "") }
    var favorites by remember { mutableStateOf(decode(prefs.getString("favorites","[]") ?: "[]")) }
    var history by remember { mutableStateOf(decode(prefs.getString("history","[]") ?: "[]")) }
    var playlists by remember { mutableStateOf(runCatching { val j=JSONObject(prefs.getString("lists","{}") ?: "{}"); j.keys().asSequence().associateWith { decode(j.getJSONArray(it).toString()) } }.getOrDefault(emptyMap<String,List<Track>>())) }
    var tab by remember { mutableStateOf("Inicio") }; var query by remember { mutableStateOf("") }; var results by remember { mutableStateOf(emptyList<Track>()) }
    var current by remember { mutableStateOf<Track?>(null) }; var queue by remember { mutableStateOf(emptyList<Track>()) }
    var busy by remember { mutableStateOf(false) }; var message by remember { mutableStateOf("") }; var settings by remember { mutableStateOf(false) }; var about by remember { mutableStateOf(false) }; var add by remember { mutableStateOf<Track?>(null) }; var listName by remember { mutableStateOf("") }; var selectedList by remember { mutableStateOf<String?>(null) }
    var createList by remember { mutableStateOf(false) }; var renameList by remember { mutableStateOf<String?>(null) }; var deleteList by remember { mutableStateOf<String?>(null) }; var menuTrack by remember { mutableStateOf<Track?>(null) }
    val scope=rememberCoroutineScope()
    val controller=remember { mutableStateOf<androidx.media3.session.MediaController?>(null) }
    DisposableEffect(Unit){
        val token=androidx.media3.session.SessionToken(ctx,android.content.ComponentName(ctx,PlaybackService::class.java))
        val future=androidx.media3.session.MediaController.Builder(ctx,token).buildAsync()
        future.addListener({runCatching { controller.value=future.get() }}, androidx.core.content.ContextCompat.getMainExecutor(ctx))
        onDispose { androidx.media3.session.MediaController.releaseFuture(future) }
    }
    val player=controller.value
    var local by remember { mutableStateOf(decode(prefs.getString("local","[]").orEmpty())) }
    var integration by remember { mutableStateOf(false) }
    var integrationMessage by remember { mutableStateOf("") }
    val importAudio=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments()){ uris ->
        scope.launch { try { val added=withContext(Dispatchers.IO){uris.mapNotNull { u -> runCatching { localTrack(ctx,u) }.getOrNull() }}; local=(local+added).distinctBy{it.id};prefs.edit().putString("local",encode(local)).apply();integrationMessage="Importados: ${added.size}" } catch(e:Exception){integrationMessage=e.message.orEmpty()} }
    }
    val exportBackup=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")){ u -> if(u!=null) scope.launch { integrationMessage=runCatching { withContext(Dispatchers.IO){writeBackup(ctx,u)};"Copia guardada" }.getOrElse{it.message.orEmpty()} } }
    val importBackup=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){ u -> if(u!=null) scope.launch { integrationMessage=runCatching { withContext(Dispatchers.IO){restoreBackup(ctx,u)};favorites=decode(prefs.getString("favorites","[]").orEmpty());history=decode(prefs.getString("history","[]").orEmpty());val j=JSONObject(prefs.getString("lists","{}").orEmpty());playlists=j.keys().asSequence().associateWith{decode(j.getJSONArray(it).toString())};selectedList=null;"Copia restaurada" }.getOrElse{it.message.orEmpty()} } }

    var audioSettings by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var autoplay by remember { mutableStateOf(prefs.getBoolean("autoplay",true)) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    val cache=remember { mutableMapOf<String,List<Track>>() }
    var playbackError by remember { mutableStateOf("") }
    var loadingAudio by remember { mutableStateOf(false) }
    var playJob by remember { mutableStateOf<Job?>(null) }
    fun saveLists(){ val j=JSONObject(); playlists.forEach { (k,v)->j.put(k,JSONArray(encode(v))) }; prefs.edit().putString("lists",j.toString()).apply() }
    fun play(t:Track,tracks:List<Track>,shuffle:Boolean=false,radio:Boolean=false){
        val c=player ?: run { message="El reproductor todavía se está conectando"; return }
        prefs.edit().putString("radioToken",if(radio) java.util.UUID.randomUUID().toString() else "").apply()
        if(radio)c.repeatMode=Player.REPEAT_MODE_OFF
        playJob?.cancel(); current=t; queue=tracks; playbackError=""; loadingAudio=true
        c.stop(); c.clearMediaItems(); c.setPlaybackSpeed(1f)
        playJob=scope.launch { try {
            val ordered=tracks.ifEmpty { listOf(t) }
            val items=ordered.map { media(it) }
            c.setMediaItems(items,ordered.indexOf(t).coerceAtLeast(0),0L); c.shuffleModeEnabled=shuffle; if(shuffle){val first=c.currentTimeline.getFirstWindowIndex(true);if(first in 0 until c.mediaItemCount)c.seekTo(first,0L)}; c.prepare(); c.play()
        } catch(e:CancellationException){throw e} catch(e:Exception){playbackError=e.message ?: "Error de reproducción"} finally {loadingAudio=false} }
    }
    fun favorite(t:Track){ favorites=if(favorites.any { it.id==t.id }) favorites.filter { it.id!=t.id } else favorites+t; prefs.edit().putString("favorites",encode(favorites)).apply() }
    var libraryQuery by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf("Original") }
    var strictSearch by remember { mutableStateOf(false) }
    var blocked by remember { mutableStateOf(prefs.getStringSet("blockedTracks",emptySet()).orEmpty().toSet()) }
    var followed by remember { mutableStateOf(prefs.getStringSet("followedArtists",emptySet()).orEmpty().toSet()) }
    var filter by remember { mutableStateOf("Todo") }
    var profile by remember { mutableStateOf("") }
    var profileTracks by remember { mutableStateOf(emptyList<Track>()) }
    var replay by remember { mutableStateOf(false) }
    var driving by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var importUrl by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf("") }
    var importBusy by remember { mutableStateOf(false) }
    fun openProfile(name:String,album:Boolean=false){profile=name;profileTracks=emptyList();tab="Perfil";scope.launch {try{val found=Sources.search(name+if(album) " album" else " music",api);if(profile==name)profileTracks=found}catch(e:Exception){if(profile==name)message=e.message.orEmpty()}}}
    var mixBusy by remember { mutableStateOf(false) }
    fun mix(mode:Int=0){
        if(mixBusy)return
        val seeds=(when(mode){1->ranked(prefs).map{it.first}+favorites;2->history.reversed()+favorites;else->favorites+ranked(prefs).map{it.first}+history}).distinctBy{it.id}.filter{it.id !in blocked && MusicFilter.titleAllowed(it.title)}
        if(seeds.isEmpty()){tab="Buscar";message="Añade canciones a favoritos para crear tu mix";return}
        mixBusy=true
        scope.launch {
            try {
                val valid=mutableListOf<Track>()
                for(t in seeds.take(30)) { Sources.validateMusic(t)?.let{valid.add(it)};if(valid.size>=10)break }
                if(valid.isEmpty()){tab="Buscar";message="No se encontraron canciones individuales verificables"} else play(valid.first(),valid,radio=true)
            } finally {mixBusy=false}
        }
    }
    fun runSearch(){
        if(query.isBlank())return
        val q=query.trim()+when(filter){"Canciones"->" music";"Artistas"->" artist";"Álbumes"->" album";else->""}; if(q.isEmpty())return
        searchJob?.cancel(); message=""; busy=true
        searchJob=scope.launch { try { results=cache[q.lowercase()] ?: Sources.search(q,api).also { if(cache.size>=30)cache.clear();cache[q.lowercase()]=it }; if(results.isEmpty())message="Sin resultados" } catch(e:CancellationException){throw e} catch(e:Exception){message=e.message ?: "Error de conexión"} finally {busy=false} }
    }
    LaunchedEffect(query,tab,filter){ if(tab=="Buscar" && query.trim().length>=3){delay(650);runSearch()} }
    LaunchedEffect(player){
        val c=player ?: return@LaunchedEffect
        if(c.mediaItemCount==0){
            val saved=decode(prefs.getString("lastQueue","[]") ?: "[]")
            if(saved.isNotEmpty()) c.setMediaItems(saved.map { media(it) },prefs.getInt("lastIndex",0).coerceIn(0,saved.lastIndex),prefs.getLong("lastPosition",0L).coerceAtLeast(0))
        }
        var previous=""
        var attempted=""
        while(true){
            val t=c.currentMediaItem?.let { track(it) }
            if(t!=null && !t.id.startsWith("podcast:") && c.isPlaying && t.id!=previous){previous=t.id;history=(listOf(t)+history.filter { it.id!=t.id }).take(100);prefs.edit().putString("history",encode(history)).apply()}
            if(c.mediaItemCount>0 && t?.id?.startsWith("podcast:")!=true) prefs.edit().putString("lastQueue",encode((0 until c.mediaItemCount).map { track(c.getMediaItemAt(it)) })).putInt("lastIndex",c.currentMediaItemIndex).putLong("lastPosition",c.currentPosition).apply()
            if(prefs.getString("radioToken", "").isNullOrEmpty() && autoplay && t!=null && !t.id.startsWith("local:") && !t.id.startsWith("podcast:") && c.playbackState==Player.STATE_ENDED && attempted!=t.id){
                attempted=t.id
                val related=runCatching { Sources.radio(t,api,emptySet()) }.getOrDefault(emptyList()).filter { candidate -> (0 until c.mediaItemCount).none { c.getMediaItemAt(it).mediaId==candidate.id } }
                if(c.currentMediaItem?.mediaId==t.id && c.playbackState==Player.STATE_ENDED && related.isNotEmpty()){val next=c.mediaItemCount;c.addMediaItems(related.map { media(it) });c.seekTo(next,0);c.prepare();c.play()}
            }
            delay(1000)
        }
    }
    BackHandler(expanded || driving || tab=="Perfil"){if(driving)driving=false else if(expanded)expanded=false else tab="Buscar"}
    Scaffold(topBar={ if(!expanded && !driving) TopAppBar(title={Row(verticalAlignment=Alignment.CenterVertically){Image(painterResource(R.drawable.logo),"VicMusic",Modifier.size(38.dp));Spacer(Modifier.width(8.dp));Text("VicMusic",color=Green)}},actions={TextButton(onClick={audioSettings=true}){Text("Audio")};TextButton(onClick={integration=true}){Text("Android")};TextButton(onClick={settings=true}){Text("Ajustes")}}) },bottomBar={ if(!expanded && !driving) Column { if(player!=null) MiniPlayer(player,{expanded=true}); NavigationBar { listOf("Inicio","Buscar","Explorar","Podcasts","Biblioteca","Local").forEach { n->NavigationBarItem(selected=tab==n,onClick={tab=n;selectedList=null;expanded=false},icon={Text(when(n){"Inicio"->"⌂";"Buscar"->"⌕";"Explorar"->"◈";"Podcasts"->"◉";"Local"->"▣";else->"♫"})},label={Text(if(n=="Biblioteca") "Biblio." else n,maxLines=1,softWrap=false,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.labelSmall)}) } } } }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if(driving && player!=null){DriveScreen(player,{driving=false},{if(favorites.isNotEmpty())play(favorites.first(),favorites,true)},{player.currentMediaItem?.let{val t=track(it);play(t,listOf(t),radio=true)}});return@Column}
            if(expanded && player!=null && player.currentMediaItem?.mediaId?.startsWith("podcast:")==true){PodcastPlayer(player){expanded=false};return@Column}
            if(expanded && player!=null) { FullPlayer(player, favorites, {favorite(it)}, {expanded=false}, {showQueue=true}, {add=it;listName=""}, {play(it,listOf(it),radio=true)}, {prefs.edit().putString("radioToken", "").apply()}, {prefs.getString("radioToken", "").orEmpty().isNotEmpty()}); return@Column }
            if(tab=="Podcasts"){PodcastScreen(player){expanded=true};return@Column}
            if(player!=null) PlaybackStatus(player)
            if(loadingAudio) LinearProgressIndicator(Modifier.fillMaxWidth())
            LazyColumn(Modifier.weight(1f).fillMaxWidth(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                val baseTracks=when(tab){"Explorar"->ranked(prefs).map{it.first};"Buscar"->if(strictSearch)results.filter{MusicFilter.accept(it)} else results;"Perfil"->profileTracks;"Local"->local;"Biblioteca"->selectedList?.let { playlists[it] } ?: favorites;else->history}
                val tracks=if(tab=="Biblioteca" || tab=="Local") baseTracks.filter{(it.title+" "+it.artist).contains(libraryQuery,true)}.let{list->when(sort){"Título"->list.sortedBy{it.title.lowercase()};"Artista"->list.sortedBy{it.artist.lowercase()};else->list}} else baseTracks
                item { when(tab){
                    "Inicio"->{PremiumHome(history,favorites,playlists.keys.toList(),mixBusy,{mix(it)},{t->play(t,history)},{tab="Biblioteca";selectedList=it},{replay=true},{if(player!=null)driving=true},{tab="Buscar"});Row(verticalAlignment=Alignment.CenterVertically){Text("Escuchado recientemente",Modifier.weight(1f),style=MaterialTheme.typography.titleLarge);if(history.isNotEmpty())TextButton(onClick={history=emptyList();prefs.edit().putString("history","[]").apply()}){Text("Limpiar")}}}
                    "Explorar"->{Text("Explorar",style=MaterialTheme.typography.headlineLarge);Text("Tus artistas y descubrimientos");followed.sorted().forEach{artist->TextButton(onClick={openProfile(artist)}){Text(artist)}};Button(onClick={mix(2)},enabled=!mixBusy){Text("Redescubrir música")};Text("Más escuchadas",style=MaterialTheme.typography.titleLarge)}
                    "Perfil"->{Text(profile,style=MaterialTheme.typography.headlineMedium);Text("Resultados relacionados del proveedor");TextButton(onClick={followed=if(profile in followed)followed-profile else followed+profile;prefs.edit().putStringSet("followedArtists",followed).apply()}){Text(if(profile in followed)"Dejar de seguir" else "Seguir artista")};Button(enabled=tracks.isNotEmpty(),onClick={play(tracks.first(),tracks)}){Text("Reproducir todo")};Text(message)}
                    "Buscar"->{Row(Modifier.horizontalScroll(rememberScrollState())){listOf("Todo","Canciones","Artistas","Álbumes").forEach{f->FilterChip(selected=filter==f,onClick={filter=f},label={Text(f)});Spacer(Modifier.width(6.dp))}};OutlinedTextField(value=query,onValueChange={query=it},label={Text("Canción o artista")},singleLine=true,keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),keyboardActions=KeyboardActions(onSearch={focus.clearFocus();keyboard?.hide();runSearch()}),modifier=Modifier.fillMaxWidth()); Button(onClick={focus.clearFocus();keyboard?.hide();runSearch()}){Text("Buscar música")}; FilterChip(selected=strictSearch,onClick={strictSearch=!strictSearch},label={Text("Solo canciones individuales")}); if(busy) LinearProgressIndicator(Modifier.fillMaxWidth()); if(message.isNotEmpty())Text(message) }
                    "Local"->{Text("Archivos locales",style=MaterialTheme.typography.headlineMedium);LibraryFilter(libraryQuery,{libraryQuery=it},sort,{sort=it});Button(onClick={importAudio.launch(arrayOf("audio/*"))}){Text("Importar audio")};Row {Button(enabled=tracks.isNotEmpty(),onClick={play(tracks.first(),tracks)}){Text("Todo")};TextButton(enabled=tracks.isNotEmpty(),onClick={play(tracks.first(),tracks,true)}){Text("Aleatorio")}}}
                    else->{Text("Tu biblioteca",style=MaterialTheme.typography.headlineMedium);LibraryFilter(libraryQuery,{libraryQuery=it},sort,{sort=it});TextButton(onClick={importing=true;importError=""}){Text("Importar lista de YouTube")}; TextButton(onClick={selectedList=null}){Text("Favoritos (${favorites.size})")}; playlists.keys.sorted().forEach { name->TextButton(onClick={selectedList=name}){Text("♫ $name (${playlists[name]?.size ?: 0})")} }; TextButton(onClick={listName="";createList=true}){Text("＋ Crear lista")}; Text(selectedList ?: "Favoritos",style=MaterialTheme.typography.titleLarge); selectedList?.let { name -> Row { TextButton(onClick={listName=name;renameList=name}){Text("Renombrar")};TextButton(onClick={deleteList=name}){Text("Eliminar lista")} } }; Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){ Button(enabled=tracks.isNotEmpty() && player!=null,onClick={play(tracks.first(),tracks)}){Text("▶ Todo")}; OutlinedButton(enabled=tracks.isNotEmpty() && player!=null,onClick={play(tracks.random(),tracks,true)}){Text("⇄ Aleatorio")} }; if(tracks.isEmpty())Text("Añade canciones desde Buscar o Favoritos usando el menú ⋮.") }
                } }
                items(tracks,key={it.id}) { t -> Row(Modifier.fillMaxWidth().clickable { play(t,tracks) }.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){ AsyncImage(model=t.image,contentDescription=null,modifier=Modifier.size(58.dp).clip(RoundedCornerShape(10.dp)),contentScale=ContentScale.Crop); Column(Modifier.weight(1f).padding(horizontal=10.dp)){Text(cleanTitle(t.title),maxLines=2);Text(t.artist,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall,maxLines=1)}; TextButton(onClick={favorite(t)}){Text(if(favorites.any { it.id==t.id }) "♥" else "♡")}; TextButton(onClick={menuTrack=t}){Text("⋮")} } }
            }
        }
    }
    if(replay)ReplayDialog(prefs){replay=false}
    if(importing)AlertDialog(onDismissRequest={if(!importBusy)importing=false},title={Text("Importar lista pública de YouTube")},text={Column{OutlinedTextField(value=importUrl,onValueChange={importUrl=it},label={Text("Enlace de lista")});Text(importError);if(importBusy)LinearProgressIndicator()}},confirmButton={TextButton(enabled=!importBusy && importUrl.isNotBlank(),onClick={importBusy=true;scope.launch{try{val (name,tracks)=Sources.importPlaylist(importUrl.trim());require(tracks.isNotEmpty()){ "Lista vacía" };playlists=playlists+(name to (playlists[name].orEmpty()+tracks).distinctBy{it.id});saveLists();selectedList=name;tab="Biblioteca";importing=false}catch(e:Exception){importError=e.message.orEmpty()}finally{importBusy=false}}}){Text("Importar")}},dismissButton={TextButton(enabled=!importBusy,onClick={importing=false}){Text("Cancelar")}})
    if(createList || renameList!=null){
        val old=renameList; val name=listName.trim(); val valid=name.isNotEmpty() && (name==old || !playlists.containsKey(name))
        AlertDialog(onDismissRequest={createList=false;renameList=null},title={Text(if(old==null) "Crear lista" else "Renombrar lista")},text={OutlinedTextField(value=listName,onValueChange={listName=it},label={Text("Nombre")},singleLine=true,isError=name.isNotEmpty() && !valid)},confirmButton={TextButton(enabled=valid,onClick={playlists=if(old==null) playlists+(name to emptyList<Track>()) else (playlists-old)+(name to playlists[old].orEmpty());saveLists();selectedList=name;tab="Biblioteca";createList=false;renameList=null}){Text("Guardar")}},dismissButton={TextButton(onClick={createList=false;renameList=null}){Text("Cancelar")}})
    }
    deleteList?.let { name -> AlertDialog(onDismissRequest={deleteList=null},title={Text("Eliminar $name")},text={Text("Las canciones de favoritos no se eliminarán.")},confirmButton={TextButton(onClick={playlists=playlists-name;saveLists();selectedList=null;deleteList=null}){Text("Eliminar")}},dismissButton={TextButton(onClick={deleteList=null}){Text("Cancelar")}}) }
    menuTrack?.let { t -> AlertDialog(onDismissRequest={menuTrack=null},title={Text(t.title)},text={Column(Modifier.heightIn(max=440.dp).verticalScroll(rememberScrollState())) {
        TextButton(onClick={blocked=if(t.id in blocked)blocked-t.id else blocked+t.id;prefs.edit().putStringSet("blockedTracks",blocked).apply();menuTrack=null}){Text(if(t.id in blocked)"Permitir recomendaciones" else "No recomendar esta canción")};TextButton(onClick={menuTrack=null;openProfile(t.artist)}){Text("Ver artista")}
        TextButton(onClick={menuTrack=null;openProfile(t.artist,true)}){Text("Buscar álbumes del artista")}
        if(!t.id.startsWith("local:")) TextButton(onClick={
            val allowed=prefs.getStringSet("travelAllowed",emptySet()).orEmpty().toMutableSet()
            if(!allowed.add(t.id))allowed.remove(t.id)
            prefs.edit().putStringSet("travelAllowed",allowed).apply();menuTrack=null
        }){Text(if(t.id in prefs.getStringSet("travelAllowed",emptySet()).orEmpty()) "Desactivar precarga de esta canción" else "Permitir precarga (contenido autorizado)")}
        if(tab=="Local") TextButton(onClick={local=local.filter{it.id!=t.id};prefs.edit().putString("local",encode(local)).apply();menuTrack=null}){Text("Quitar archivo de biblioteca")}
        if(tab=="Inicio") TextButton(onClick={history=history.filter{it.id!=t.id};prefs.edit().putString("history",encode(history)).apply();menuTrack=null}){Text("Quitar de recientes")}
        TextButton(enabled=player!=null,onClick={play(t,listOf(t),radio=true);menuTrack=null}){Text("◉ Iniciar radio")}
        TextButton(onClick={favorite(t);menuTrack=null}){Text(if(favorites.any{it.id==t.id}) "Quitar de favoritos" else "Añadir a favoritos")}
        TextButton(onClick={menuTrack=null;add=t;listName=""}){Text("Añadir a una lista")}
        TextButton(enabled=player!=null,onClick={player?.let { c -> if(c.mediaItemCount==0) play(t,listOf(t)) else c.addMediaItem((c.currentMediaItemIndex+1).coerceIn(0,c.mediaItemCount),media(t)) };menuTrack=null}){Text("Reproducir a continuación")}
        TextButton(enabled=player!=null,onClick={player?.let { c -> if(c.mediaItemCount==0) play(t,listOf(t)) else c.addMediaItem(media(t)) };menuTrack=null}){Text("Añadir a la cola")}
        if(tab=="Biblioteca") selectedList?.let { name -> TextButton(onClick={playlists=playlists+(name to playlists[name].orEmpty().filter{it.id!=t.id});saveLists();menuTrack=null}){Text("Quitar de esta lista")} }
    }},confirmButton={TextButton(onClick={menuTrack=null}){Text("Cerrar")}}) }
    if(integration) AlertDialog(onDismissRequest={integration=false},title={Text("Integración Android")},text={Column {Text("Android Auto: favoritos, listas y archivos locales. Widget: añadir desde el lanzador de Android.");TextButton(onClick={exportBackup.launch("VicMusic-backup.json")}){Text("Exportar copia")};TextButton(onClick={importBackup.launch(arrayOf("application/json","text/plain"))}){Text("Restaurar copia (fusionar)")};Text(integrationMessage)}},confirmButton={TextButton(onClick={integration=false}){Text("Cerrar")}})
    if(audioSettings) AudioSettings(prefs){audioSettings=false}
    if(showQueue && player!=null) QueueDialog(player){showQueue=false}
    if(about) AboutDialog { about=false; settings=true }
    if(settings) AlertDialog(onDismissRequest={settings=false},title={Text("Ajustes")},text={Column(Modifier.verticalScroll(rememberScrollState())){Text("Apariencia");Row{listOf("Oscuro","Claro","Sistema").forEach{mode->TextButton(onClick={prefs.edit().putString("theme",mode).apply()}){Text(mode)}}};Row(verticalAlignment=Alignment.CenterVertically){Text("Reproducción automática",Modifier.weight(1f));Switch(checked=autoplay,onCheckedChange={autoplay=it;prefs.edit().putBoolean("autoplay",it).apply()})};Text("YouTube directo y SoundCloud están disponibles automáticamente. Piped es opcional; deja la URL vacía para no usarlo."); OutlinedTextField(value=api,onValueChange={api=it},label={Text("URL de la API Piped")},singleLine=true); TextButton(onClick={ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/TeamPiped/Piped/wiki/Instances")))}){Text("Consultar instancias Piped")}; HorizontalDivider(); TextButton(onClick={settings=false;about=true}){Text("Acerca de VicMusic")} }},confirmButton={TextButton(onClick={prefs.edit().putString("endpoint",api.trim()).apply();api=api.trim();settings=false}){Text("Guardar")}},dismissButton={TextButton(onClick={settings=false}){Text("Cerrar")}})
    add?.let { t->AlertDialog(onDismissRequest={add=null},title={Text("Añadir a lista")},text={Column(Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState())){playlists.keys.sorted().forEach { name->TextButton(onClick={playlists=playlists+(name to ((playlists[name] ?: emptyList())+t).distinctBy { it.id });saveLists();add=null}){Text(name)} };OutlinedTextField(value=listName,onValueChange={listName=it},label={Text("Nueva lista")})}},confirmButton={TextButton(enabled=listName.isNotBlank(),onClick={val n=listName.trim();playlists=playlists+(n to ((playlists[n] ?: emptyList())+t).distinctBy { it.id });saveLists();add=null}){Text("Crear y añadir")}}) }
}
internal fun media(t:Track)=MediaItem.Builder().setMediaId(t.id).setUri(if(t.id.startsWith("local:")) t.id.removePrefix("local:") else "vicmusic://track/${Uri.encode(t.id)}").setMediaMetadata(MediaMetadata.Builder().setTitle(t.title).setArtist(t.artist).setArtworkUri(Uri.parse(t.image)).build()).build()
internal fun track(m:MediaItem)=Track(m.mediaId,m.mediaMetadata.title?.toString().orEmpty(),m.mediaMetadata.artist?.toString().orEmpty(),m.mediaMetadata.artworkUri?.toString().orEmpty())
private fun toggle(p:Player){if(p.playWhenReady && p.playbackState!=Player.STATE_ENDED && p.playbackState!=Player.STATE_IDLE)p.pause() else {if(p.playbackState==Player.STATE_IDLE)p.prepare();if(p.playbackState==Player.STATE_ENDED)p.seekToDefaultPosition();p.play()}}
private fun time(ms:Long):String {val sec=ms.coerceAtLeast(0)/1000;return "%d:%02d".format(sec/60,sec%60)}
@Composable private fun tick(p:Player):Int {var n by remember(p){mutableIntStateOf(0)};LaunchedEffect(p){while(true){n++;delay(300)}};return n}
@Composable private fun MiniPlayer(p:Player,open:()->Unit){val tick=tick(p);val t=remember(tick,p){p.currentMediaItem?.let {track(it)}} ?: return
    Surface(color=MaterialTheme.colorScheme.surfaceVariant,shape=RoundedCornerShape(12.dp),modifier=Modifier.padding(8.dp)){Column {Row(Modifier.fillMaxWidth().clickable(onClick=open).padding(8.dp),verticalAlignment=Alignment.CenterVertically){AsyncImage(t.image,null,Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),contentScale=ContentScale.Crop);Column(Modifier.weight(1f).padding(8.dp)){Text(t.title,maxLines=1,overflow=TextOverflow.Ellipsis);Text(t.artist,maxLines=1,style=MaterialTheme.typography.bodySmall)};TextButton(onClick={toggle(p)}){Text(if(p.playWhenReady && p.playbackState!=Player.STATE_IDLE && p.playbackState!=Player.STATE_ENDED)"Ⅱ" else "▶")};TextButton(onClick={p.seekToNextMediaItem()},enabled=p.hasNextMediaItem()){Text("⏭")}};LinearProgressIndicator(progress={if(p.duration>0)(p.currentPosition.toFloat()/p.duration).coerceIn(0f,1f) else 0f},modifier=Modifier.fillMaxWidth())}}
}
@Composable private fun FullPlayer(p:Player,favorites:List<Track>,favorite:(Track)->Unit,close:()->Unit,queue:()->Unit,add:(Track)->Unit,startRadio:(Track)->Unit,stopRadio:()->Unit,radioActive:()->Boolean){val tick=tick(p);val t=remember(tick,p){p.currentMediaItem?.let {track(it)}};val duration=p.duration.coerceAtLeast(0);var lyrics by remember {mutableStateOf(false)};var drag by remember {mutableStateOf<Float?>(null)}
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceVariant,MaterialTheme.colorScheme.background))).padding(horizontal=16.dp,vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){TextButton(onClick=close){Text("⌄ Volver")};Spacer(Modifier.weight(1f));Text(if(remember(tick){radioActive()}) "RADIO INTELIGENTE" else "REPRODUCIENDO AHORA",maxLines=1,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.labelSmall)}
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)){
            BoxWithConstraints(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){
                AsyncImage(t?.image,null,Modifier.size(minOf(maxWidth,280.dp)).clip(RoundedCornerShape(24.dp)),contentScale=ContentScale.Crop)
            }
        Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(cleanTitle(t?.title.orEmpty()),style=MaterialTheme.typography.titleLarge,maxLines=2,overflow=TextOverflow.Ellipsis);Text(t?.artist.orEmpty(),maxLines=1,overflow=TextOverflow.Ellipsis)};TextButton(onClick={t?.let(favorite)}){Text(if(favorites.any {it.id==t?.id})"♥" else "♡")}}
        Row { TextButton(onClick={p.shuffleModeEnabled=!p.shuffleModeEnabled}){Text(if(p.shuffleModeEnabled) "Aleatorio: activado" else "Aleatorio: desactivado",color=if(p.shuffleModeEnabled)Green else MaterialTheme.colorScheme.onSurface)};TextButton(onClick={t?.let(add)}){Text("＋ Lista")} }; TextButton(onClick={if(radioActive())stopRadio() else t?.let(startRadio)}){Text(if(remember(tick){radioActive()}) "Desactivar radio" else "◉ Iniciar radio")}; Text("Volumen");Slider(value=p.volume,onValueChange={p.volume=it});TextButton(onClick={lyrics=true},enabled=t!=null){Text("Letras sincronizadas")};if(lyrics && t!=null)LyricsDialog(t,p){lyrics=false}
        if(p.playbackState==Player.STATE_BUFFERING)LinearProgressIndicator(Modifier.fillMaxWidth())
        p.playerError?.let {Text(it.cause?.message ?: it.message.orEmpty(),color=MaterialTheme.colorScheme.error);Button(onClick={p.prepare();p.play()}){Text("Reintentar")}}
        }
        HorizontalDivider()
        Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
        Slider(value=drag ?: if(duration>0)(p.currentPosition.toFloat()/duration).coerceIn(0f,1f) else 0f,onValueChange={drag=it},onValueChangeFinished={drag?.let {p.seekTo((it*duration).toLong())};drag=null},enabled=duration>0)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(time(drag?.let {(it*duration).toLong()} ?: p.currentPosition));Text(time(duration))}
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){TextButton(modifier=Modifier.weight(1f),contentPadding=PaddingValues(0.dp),onClick={p.shuffleModeEnabled=!p.shuffleModeEnabled}){Text("⇄",color=if(p.shuffleModeEnabled)Green else MaterialTheme.colorScheme.onSurface)};TextButton(modifier=Modifier.weight(1f),contentPadding=PaddingValues(0.dp),onClick={p.seekToPrevious()}){Text("⏮")};Button(modifier=Modifier.weight(1.3f),contentPadding=PaddingValues(0.dp),onClick={toggle(p)}){Text(if(p.playWhenReady && p.playbackState!=Player.STATE_IDLE && p.playbackState!=Player.STATE_ENDED)"Ⅱ" else "▶")};TextButton(modifier=Modifier.weight(1f),contentPadding=PaddingValues(0.dp),onClick={p.seekToNextMediaItem()},enabled=p.hasNextMediaItem()){Text("⏭")};TextButton(modifier=Modifier.weight(1f),contentPadding=PaddingValues(0.dp),onClick={p.repeatMode=(p.repeatMode+1)%3}){Text(if(p.repeatMode==Player.REPEAT_MODE_ONE)"↻1" else "↻",color=if(p.repeatMode!=Player.REPEAT_MODE_OFF)Green else MaterialTheme.colorScheme.onSurface)}}
        Row {OutlinedButton(onClick={stopRadio();p.pause();p.stop();p.seekTo(0)}){Text("■ Stop")};Spacer(Modifier.width(8.dp));OutlinedButton(onClick=queue){Text("Cola")}}
        }
    }
}
@Composable private fun QueueDialog(p:Player,close:()->Unit){val tick=tick(p);val tracks=remember(tick,p){(0 until p.mediaItemCount).map {track(p.getMediaItemAt(it))}};AlertDialog(onDismissRequest=close,title={Text("Cola de reproducción")},text={LazyColumn(Modifier.heightIn(max=420.dp)){item { TextButton(onClick={p.shuffleModeEnabled=!p.shuffleModeEnabled}){Text(if(p.shuffleModeEnabled) "Aleatorio activado" else "Activar aleatorio")} };itemsIndexed(tracks){i,t->Column {Text(t.title,color=if(i==p.currentMediaItemIndex)Green else MaterialTheme.colorScheme.onSurface);Row {TextButton(onClick={p.seekTo(i,0);p.prepare();p.play()}){Text("▶")};TextButton(enabled=i>0,onClick={p.moveMediaItem(i,i-1)}){Text("↑")};TextButton(enabled=i<tracks.lastIndex,onClick={p.moveMediaItem(i,i+1)}){Text("↓")};TextButton(onClick={p.removeMediaItem(i)}){Text("Quitar")}}}}}},confirmButton={TextButton(onClick=close){Text("Cerrar")}})}

@Composable private fun PlaybackStatus(p:Player){val n=tick(p);val error=remember(n,p){p.playerError};if(error!=null){Text(error.cause?.message ?: error.message.orEmpty(),color=MaterialTheme.colorScheme.error);TextButton(onClick={p.prepare();p.play()}){Text("Reintentar")}}}
