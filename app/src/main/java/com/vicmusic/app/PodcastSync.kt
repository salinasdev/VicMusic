package com.vicmusic.app
import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
class PodcastSync(ctx:Context,params:WorkerParameters):CoroutineWorker(ctx,params){
    override suspend fun doWork():Result {val store=PodcastStore(applicationContext);var failed=false;for(s in store.followed()){try{store.rememberAll(PodcastNetwork.feed(s).second)}catch(e:CancellationException){throw e}catch(e:Exception){failed=true}};return if(failed)Result.retry() else Result.success()}
    companion object {fun schedule(ctx:Context){val request=PeriodicWorkRequestBuilder<PodcastSync>(6,TimeUnit.HOURS).setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build();WorkManager.getInstance(ctx).enqueueUniquePeriodicWork("podcast-sync",ExistingPeriodicWorkPolicy.KEEP,request)}}
}
