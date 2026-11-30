package com.vicmusic.app

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable internal fun VicTheme(content:@Composable ()->Unit){
    val ctx=LocalContext.current
    val prefs=remember{ctx.getSharedPreferences("vicmusic",Context.MODE_PRIVATE)}
    var theme by remember{mutableStateOf(prefs.getString("theme","Oscuro"))}
    DisposableEffect(prefs){val listener=android.content.SharedPreferences.OnSharedPreferenceChangeListener{p,k->if(k=="theme")theme=p.getString(k,"Oscuro")};prefs.registerOnSharedPreferenceChangeListener(listener);onDispose{prefs.unregisterOnSharedPreferenceChangeListener(listener)}}
    val dark=theme=="Oscuro" || (theme=="Sistema" && isSystemInDarkTheme())
    MaterialTheme(colorScheme=if(dark)darkColorScheme(primary=Color(0xFF42E89B),onPrimary=Color(0xFF082218),background=Color(0xFF080D0B),surface=Color(0xFF141D19),surfaceVariant=Color(0xFF20352B),onSurfaceVariant=Color(0xFFB4C8BE)) else lightColorScheme(primary=Color(0xFF006B43),surface=Color(0xFFF4FAF6),background=Color(0xFFF9FCFA),surfaceVariant=Color(0xFFDCECE2)),content=content)
}
@Composable internal fun PremiumHome(history:List<Track>,favorites:List<Track>,lists:List<String>,busy:Boolean,mix:(Int)->Unit,play:(Track)->Unit,library:(String?)->Unit,replay:()->Unit,drive:()->Unit,search:()->Unit){
    val hour=java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    Column(verticalArrangement=Arrangement.spacedBy(14.dp)){
        Text(when(hour){in 5..11->"Buenos días";in 12..19->"Buenas tardes";else->"Buenas noches"},style=MaterialTheme.typography.headlineLarge)
        Text("Tu música, a tu manera",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick={library(null)},modifier=Modifier.weight(1f)){Text("Favoritos · ${favorites.size}")};OutlinedButton(onClick=replay,modifier=Modifier.weight(1f)){Text("Replay")}}
        Text("Hecho para ti",style=MaterialTheme.typography.titleLarge)
        LazyRow(horizontalArrangement=Arrangement.spacedBy(12.dp)){items(listOf("Tu Mix","Más escuchadas","Redescubre")){name->val index=listOf("Tu Mix","Más escuchadas","Redescubre").indexOf(name);Box(Modifier.width(150.dp).height(150.dp).clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(listOf(Color(0xFF126644),Color(0xFF345A78),Color(0xFF685076))[index],Color(0xFF101A16)))).clickable(enabled=!busy){mix(index)}.padding(14.dp)){Column(Modifier.align(Alignment.BottomStart)){Text("VICMUSIC",color=Color(0xFFB6E9D1),style=MaterialTheme.typography.labelSmall);Text(name,color=Color.White,style=MaterialTheme.typography.titleLarge);Text(if(busy)"Preparando…" else "Reproducir  ▶",color=Color.White,style=MaterialTheme.typography.labelMedium)}}}}
        if(history.isNotEmpty()){Text("Continuar escuchando",style=MaterialTheme.typography.titleLarge);LazyRow(horizontalArrangement=Arrangement.spacedBy(12.dp)){items(history.take(12),key={it.id}){t->Column(Modifier.width(112.dp).clickable{play(t)}){AsyncImage(t.image,null,Modifier.size(112.dp).clip(RoundedCornerShape(14.dp)),contentScale=ContentScale.Crop);Text(cleanTitle(t.title),maxLines=1,overflow=TextOverflow.Ellipsis);Text(t.artist,maxLines=1,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.bodySmall)}}}}else TextButton(onClick=search){Text("Encuentra tu primera canción")}
        if(lists.isNotEmpty()){Text("Tus listas",style=MaterialTheme.typography.titleLarge);LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){items(lists){name->AssistChip(onClick={library(name)},label={Text(name)})}}}
        OutlinedButton(onClick=drive,modifier=Modifier.fillMaxWidth()){Text("Modo conducción")}
    }
}
@Composable internal fun LibraryFilter(query:String,change:(String)->Unit,sort:String,sortChange:(String)->Unit){OutlinedTextField(query,change,modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Buscar en biblioteca")});Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Original","Título","Artista").forEach{FilterChip(selected=sort==it,onClick={sortChange(it)},label={Text(it)})}}}
