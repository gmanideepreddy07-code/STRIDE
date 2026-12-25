package app.stride

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection

internal object ReleaseFeed {
    fun status(tag:String,installed:Int):String {
        val publicCode=requireNotNull(code(tag))
        val version=tag.substringBeforeLast("-").removePrefix("v")
        return when {
            publicCode<installed -> "This phone is ahead of the public release · $version ($publicCode)"
            publicCode==installed -> "Latest public version installed · $version ($publicCode)"
            else -> "Update available · $version ($publicCode)"
        }
    }
    const val repo="gmanideepreddy07-code/STRIDE-updates"
    const val maxBytes=150_000_000L
    fun code(tag:String)=Regex("""v[0-9]+[.][0-9]+[.][0-9]+-([1-9][0-9]*)""")
        .matchEntire(tag)?.groupValues?.get(1)?.toIntOrNull()
    fun allowed(url:URL)=url.protocol=="https" && url.port in listOf(-1,443) &&
        url.userInfo==null && url.host in setOf("api.github.com","github.com","release-assets.githubusercontent.com","objects.githubusercontent.com")
    fun due(now:Long,last:Long)=now<last || now-last>=60*60*1000L
}

internal data class NewBuild(val version:String,val code:Int,val notes:String,val url:String,val sha:String,val size:Long)
private fun <T> request(address:String,read:(HttpsURLConnection)->T):T {
    var url=URL(address)
    repeat(5) {
        require(ReleaseFeed.allowed(url))
        val c=url.openConnection() as HttpsURLConnection
        try {
            c.instanceFollowRedirects=false
            c.connectTimeout=12000
            c.readTimeout=25000
            c.setRequestProperty("User-Agent","STRIDE-Android")
            when(c.responseCode) {
                200 -> return read(c)
                301,302,303,307,308 -> url=URL(url,c.getHeaderField("Location"))
                else -> error("Release unavailable")
            }
        } finally { c.disconnect() }
    }
    error("Too many redirects")
}

@Suppress("DEPRECATION")
private fun Context.installedSigners()=packageManager.getPackageInfo(packageName,PackageManager.GET_SIGNING_CERTIFICATES)
    .signingInfo!!.apkContentsSigners.toSet().also { require(it.isNotEmpty()) }

internal fun latest(context:Context):Pair<String,NewBuild?> {
    val json=request("https://api.github.com/repos/"+ReleaseFeed.repo+"/releases/latest") { c ->
        val body=StringBuilder()
        c.inputStream.bufferedReader().use { reader ->
            val buf=CharArray(4096)
            while(true) {
                val n=reader.read(buf)
                if(n<0) break
                require(body.length+n<=512_000)
                body.append(buf,0,n)
            }
        }
        JSONObject(body.toString())
    }
    require(!json.getBoolean("draft") && !json.getBoolean("prerelease"))
    val tag=json.getString("tag_name")
    val code=requireNotNull(ReleaseFeed.code(tag))
    if(code<=BuildConfig.VERSION_CODE) return tag to null
    val legacy=context.installedSigners().any {
        MessageDigest.getInstance("SHA-1").digest(it.toByteArray()).toHex()=="f5784554725bb8e5b5211d810d156cde82e3456b"
    }
    val name=if(legacy) "STRIDE-legacy.apk" else "STRIDE.apk"
    val list=json.getJSONArray("assets")
    val item=(0 until list.length()).map { list.getJSONObject(it) }.single { it.getString("name")==name }
    val url="https://github.com/"+ReleaseFeed.repo+"/releases/download/"+tag+"/"+name
    require(item.getString("browser_download_url")==url)
    val size=item.getLong("size")
    require(size in 1..ReleaseFeed.maxBytes)
    val digest=item.getString("digest")
    require(digest.matches(Regex("sha256:[0-9a-f]{64}")))
    return tag to NewBuild(tag.substringBeforeLast("-"),code,json.optString("body").take(4000),url,digest.substringAfter(':'),size)
}

private fun ByteArray.toHex()=joinToString("") { "%02x".format(it) }

@Suppress("DEPRECATION")
private suspend fun download(ctx:Context,build:NewBuild):File=withContext(Dispatchers.IO) {
    val dir=File(ctx.cacheDir,"updates").apply { mkdirs() }
    val file=File.createTempFile("stride-", ".apk",dir)
    try {
        val digest=MessageDigest.getInstance("SHA-256")
        val job=currentCoroutineContext()
        var count=0L
        request(build.url) { c ->
            c.inputStream.use { src -> file.outputStream().use { dst ->
                val bytes=ByteArray(65536)
                while(true) {
                    job.ensureActive()
                    val n=src.read(bytes)
                    if(n<0) break
                    count+=n
                    require(count<=build.size)
                    digest.update(bytes,0,n)
                    dst.write(bytes,0,n)
                }
            } }
        }
        require(count==build.size && digest.digest().toHex()==build.sha)
        val info=requireNotNull(ctx.packageManager.getPackageArchiveInfo(file.path,PackageManager.GET_SIGNING_CERTIFICATES))
        require(info.packageName==ctx.packageName && info.longVersionCode==build.code.toLong() && info.longVersionCode>BuildConfig.VERSION_CODE)
        require(info.signingInfo!!.apkContentsSigners.toSet()==ctx.installedSigners())
        file
    } catch(e:Exception) { file.delete(); throw e }
}

private object Updates {
    var busy by mutableStateOf(false)
    var status by mutableStateOf("")
    var pending by mutableStateOf<NewBuild?>(null)
    var manual by mutableIntStateOf(0)
}

internal fun Context.supportsUpdates():Boolean = try {
    val info:android.content.pm.PackageInfo?=packageManager.getPackageInfo(packageName,PackageManager.GET_PERMISSIONS)
    info?.requestedPermissions?.contains("android.permission.REQUEST_INSTALL_PACKAGES")==true
} catch(_:PackageManager.NameNotFoundException) { false }
catch(_:SecurityException) { false }

@Composable internal fun UpdateControl() {
    val ctx=LocalContext.current
    if(remember { ctx.supportsUpdates() }) {
        Column(Modifier.fillMaxWidth().innerGlass().padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text("Installed · "+BuildConfig.VERSION_NAME.removeSuffix("-github")+" ("+BuildConfig.VERSION_CODE+")",style=MaterialTheme.typography.titleMedium)
            if(Updates.status.isNotEmpty()) Text(Updates.status,style=MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick={Updates.manual++},enabled=!Updates.busy,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
            Text(if(Updates.busy) "Checking GitHub…" else "Check for updates")
        }
        }
    }
}

@Composable internal fun UpdatePrompt() {
    val ctx=LocalContext.current
    if(!remember { ctx.supportsUpdates() }) return
    val prefs=remember { ctx.getSharedPreferences("release_checks",0) }
    var resumed by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumed++ }
    var handled by remember { mutableIntStateOf(Updates.manual) }
    LaunchedEffect(resumed,Updates.manual) {
        val manual=handled!=Updates.manual
        handled=Updates.manual
        if(Updates.pending!=null || (!manual && !ReleaseFeed.due(System.currentTimeMillis(),prefs.getLong("last",0)))) return@LaunchedEffect
        Updates.busy=true
        try {
            val (tag,candidate)=withContext(Dispatchers.IO) {
                File(ctx.cacheDir,"updates").listFiles()?.filter { it.name.startsWith("stride-") && it.lastModified()<System.currentTimeMillis()-86400000 }?.forEach { it.delete() }
                latest(ctx)
            }
            prefs.edit().putLong("last",System.currentTimeMillis()).apply()
            AppAlerts.reviewed(ctx,candidate?.code ?: BuildConfig.VERSION_CODE)
            Updates.pending=candidate
            Updates.status=ReleaseFeed.status(tag,BuildConfig.VERSION_CODE)
        } catch(e:CancellationException) {throw e}
        catch(_:Exception) { Updates.status="Could not reach the release feed. Try again." }
        finally { Updates.busy=false }
    }
    val build=Updates.pending ?: return
    var progress by remember(build) { mutableStateOf(false) }
    var issue by remember(build) { mutableStateOf("") }
    var ready by remember(build) { mutableStateOf<File?>(null) }
    val scope=rememberCoroutineScope()
    fun dismiss() { Updates.pending=null }
    AlertDialog(onDismissRequest=::dismiss,title={Text("STRIDE "+build.version+" is available")},
        text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(build.notes)
            Text("GitHub · "+(build.size/1000000)+" MB · Android will ask before installation.")
            if(progress) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Downloading and checking the update…") }
            if(issue.isNotEmpty()) Text(issue)
        }},
        dismissButton={TextButton(onClick=::dismiss){Text(if(progress) "Cancel" else "Later")}},
        confirmButton={Button(enabled=!progress,onClick={
            scope.launch {
                progress=true
                try {
                    if(!ctx.packageManager.canRequestPackageInstalls()) {
                        issue="If you allow STRIDE to install updates, come back and tap Update now again."
                        ctx.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+ctx.packageName)))
                    } else {
                        val file=ready?.takeIf { it.exists() } ?: download(ctx,build).also { ready=it }
                        val uri=FileProvider.getUriForFile(ctx,ctx.packageName+".updates",file)
                        ctx.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive")
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                        dismiss()
                    }
                } catch(e:CancellationException){throw e}
                catch(_:Exception){issue="Couldn’t verify or open the update. Your current version is safe. Try again."}
                finally {progress=false}
            }
        }) { Text("Update now") }})
}
