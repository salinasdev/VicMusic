package com.vicmusic.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.media.MediaMetadataRetriever
import android.provider.OpenableColumns
import org.json.JSONObject
import org.json.JSONArray

internal fun localTrack(ctx:Context,u:Uri):Track {
    ctx.contentResolver.takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION)
    val name=ctx.contentResolver.query(u,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use { if(it.moveToFirst())it.getString(0) else null } ?: "Audio local"
    val r=MediaMetadataRetriever()
    return try { r.setDataSource(ctx,u);Track("local:$u",r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE) ?: name,r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST) ?: "Archivo local","") } catch(e:Exception){Track("local:$u",name,"Archivo local","")} finally {r.release()}
}
internal fun writeBackup(ctx:Context,u:Uri){
    val p=ctx.getSharedPreferences("vicmusic",0)
    val j=JSONObject().put("format",1)
    for(k in listOf("favorites","history","lists"))j.put(k,p.getString(k,if(k=="lists")"{}" else "[]"))
    requireNotNull(ctx.contentResolver.openOutputStream(u)).bufferedWriter().use{it.write(j.toString(2))}
}
internal fun restoreBackup(ctx:Context,u:Uri){
    val p=ctx.getSharedPreferences("vicmusic",0)
    val raw=requireNotNull(ctx.contentResolver.openInputStream(u)).bufferedReader().use { r -> val b=CharArray(2_000_001);var n=0;while(n<b.size){val k=r.read(b,n,b.size-n);if(k<0)break;n+=k};require(n<=2_000_000){"Copia demasiado grande"};String(b,0,n) }
    val j=JSONObject(raw);require(j.getInt("format")==1){"Formato no compatible"}
    fun validated(a:JSONArray)= (0 until a.length()).map{Track.from(a.getJSONObject(it))}.filterNot{it.id.startsWith("local:")}
    val e=p.edit()
    for(k in listOf("favorites","history")){val merged=(decode(p.getString(k,"[]").orEmpty())+validated(JSONArray(j.getString(k)))).distinctBy{it.id};e.putString(k,encode(merged))}
    val old=JSONObject(p.getString("lists","{}").orEmpty());val incoming=JSONObject(j.getString("lists"));incoming.keys().forEach { k -> old.put(k,JSONArray(encode((decode(old.optJSONArray(k)?.toString() ?: "[]")+validated(incoming.getJSONArray(k))).distinctBy{it.id}))) };e.putString("lists",old.toString());check(e.commit()){ "No se pudo guardar la copia" }
}
