package com.vicmusic.app

import android.content.Context
import android.net.Uri
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.CancellationException

/** Session-only prefetch of explicitly authorized progressive audio. Never exposes partial files. */
internal class TravelPreload(context:Context){
    private val prefs=context.getSharedPreferences("vicmusic",Context.MODE_PRIVATE)
    private val root=File(context.cacheDir,"travel-audio").apply { deleteRecursively();mkdirs() }
    private val http=OkHttpClient.Builder().connectTimeout(10,TimeUnit.SECONDS).readTimeout(15,TimeUnit.SECONDS).callTimeout(45,TimeUnit.SECONDS).build()
    private val limit=24L*1024*1024
    private val budget=120L*1024*1024
    private val retry=mutableMapOf<String,Long>()
    @Volatile private var closed=false
    private fun allowed(id:String)=!id.startsWith("local:") && id in prefs.getStringSet("travelAllowed",emptySet()).orEmpty()
    private fun file(id:String,quality:String):File {
        val key=MessageDigest.getInstance("SHA-256").digest("$id|$quality".toByteArray()).joinToString(""){"%02x".format(it.toInt() and 255)}
        return File(root,"$key.audio")
    }
    fun ready(id:String,quality:String):Uri? = if(!closed && allowed(id))file(id,quality).takeIf{it.isFile && it.length()>0}?.let{Uri.fromFile(it)} else null
    suspend fun prepare(ids:List<String>,quality:String,endpoint:String){
        for(id in ids.distinct()){
            currentCoroutineContext().ensureActive()
            if(closed || !allowed(id) || ready(id,quality)!=null)continue
            val target=file(id,quality)
            val now=android.os.SystemClock.elapsedRealtime()
            if(now<(retry[target.name]?:0L))continue
            // No eviction while a player may be reading a file. Stop at the session budget.
            if(root.listFiles().orEmpty().sumOf{it.length()}+limit>budget)break
            val temp=File(root,target.name+".part")
            try {
                val url=Sources.resolve(id,endpoint,quality)
                http.newCall(Request.Builder().url(url).build()).execute().use { response ->
                    if(!response.isSuccessful || response.code!=200)error("HTTP ${response.code}")
                    val body=response.body ?: error("Sin audio")
                    val expected=body.contentLength()
                    if(expected>limit)error("Pista demasiado grande")
                    var total=0L
                    body.byteStream().use { input -> temp.outputStream().use { output ->
                        val bytes=ByteArray(32768)
                        while(true){currentCoroutineContext().ensureActive();if(closed || !allowed(id))error("Precarga cancelada")
                            val n=input.read(bytes);if(n<0)break;total+=n;if(total>limit)error("Pista demasiado grande");output.write(bytes,0,n)
                        }
                    } }
                    if(total==0L || (expected>=0 && expected!=total) || closed || !allowed(id))error("Audio incompleto")
                    if(!temp.renameTo(target))error("No se pudo guardar")
                }
            }catch(e:CancellationException){throw e}catch(e:Exception){retry[target.name]=now+60000}finally{temp.delete()}
        }
    }
    fun close(){closed=true;http.dispatcher.cancelAll();root.deleteRecursively()}
}
