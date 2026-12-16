package app.stride

import androidx.compose.runtime.*
import androidx.compose.ui.platform.*
import androidx.health.connect.client.HealthConnectClient
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.domain.HealthHistoryImporter
import java.time.*
import kotlinx.coroutines.*

@Composable fun HealthSyncOnOpen() {
    if(LocalInspectionMode.current) return
    val ctx=LocalContext.current.applicationContext
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val prefs=ctx.getSharedPreferences("compare_access",0)
            if(!prefs.getBoolean("sync_on_open",false)) return@repeatOnLifecycle
            val now=Instant.now()
            if(now.toEpochMilli()-prefs.getLong("last_sync",0) in 0L..900000L) return@repeatOnLifecycle
            try {
                val source=HealthConnectHistorySource(HealthConnectClient.getOrCreate(ctx))
                val history=HealthHistoryImporter(source).read(7,now,ZoneId.systemDefault())
                if(!source.grantedMetrics().containsAll(history.allowed)) throw SecurityException()
                currentCoroutineContext().ensureActive()
                if(!prefs.getBoolean("sync_on_open",false)) return@repeatOnLifecycle
                PrivateHealthStore(ctx).progress(history)
                prefs.edit().putLong("last_sync",now.toEpochMilli()).putBoolean("sync_failed",false).apply()
            } catch(e:CancellationException) { throw e }
            catch(_:Exception) { prefs.edit().putBoolean("sync_failed",true).apply() }
        }
    }
}
