package app.stride

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import app.stride.domain.*
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import kotlinx.coroutines.*

/** Store only keyed fingerprints. Never persist a friend's name or reading here. */
internal suspend fun checkChanges(context:Context,account:String,span:Int,end:String,
    rows:Map<String,List<SharedAverage>>,markSeen:Boolean=true):Map<String,Set<String>> = withContext(Dispatchers.IO) {
    val prefs=context.getSharedPreferences("comparison_"+account,Context.MODE_PRIVATE)
    val key="checkedV1_"+span
    val alias="stride.board.change.v1"
    try {
        val store=KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing=store.getKey(alias,null) as? SecretKey
        if(existing==null && !markSeen) return@withContext emptyMap()
        val secret=existing ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256,"AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_SIGN).build())
            generateKey()
        }
        // Derive an ephemeral per-account key once per check, not a keystore call per row.
        val derived=Mac.getInstance("HmacSHA256").run { init(secret);doFinal(account.toByteArray()) }
        val mac=Mac.getInstance("HmacSHA256").apply { init(javax.crypto.spec.SecretKeySpec(derived,"HmacSHA256")) }
        val result=GroupPulse.compare(rows,span,end,if(existing==null) null else prefs.getStringSet(key,null)) {
            android.util.Base64.encodeToString(mac.doFinal(it.toByteArray()),android.util.Base64.NO_WRAP)
        }
        ensureActive()
        if(markSeen) prefs.edit().putStringSet(key,result.seen).apply()
        result.changed
    } catch(e:CancellationException) { throw e }
    catch(_:Exception) { emptyMap() }
}
