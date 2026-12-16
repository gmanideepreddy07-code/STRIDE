package app.stride

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import app.stride.domain.*
import java.io.File
import java.security.KeyStore
import java.time.Instant
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One explicitly saved snapshot, outside Room and Android backup. No raw records or logging. */
class PrivateHealthStore(context: Context) {
    private val consent=context.applicationContext.getSharedPreferences("compare_access",Context.MODE_PRIVATE)
    private val calls=context.applicationContext.getSharedPreferences("day_calls",Context.MODE_PRIVATE)
    private val file = AtomicFile(File(context.applicationContext.noBackupFilesDir, "private-health-v1.bin"))
    private val xpFile=AtomicFile(File(context.applicationContext.noBackupFilesDir,"personal-xp-v1.bin"))
    private val xpAlias="stride.personal.xp.v1"
    private val alias = "stride.private.history.v1"

    suspend fun save(history: HealthHistory) = withContext(Dispatchers.IO) { synchronized(lock) {
        val encrypted = PrivateHistoryCodec.encrypt(history, key(create = true)!!)
        val output = file.startWrite()
        try { output.write(encrypted); file.finishWrite(output) }
        catch (e: Exception) { file.failWrite(output); throw e }
    } }

    suspend fun load(allowed: Set<HealthMetric>): HealthHistory? = withContext(Dispatchers.IO) { synchronized(lock) {
        if (!file.baseFile.exists()) return@synchronized null
        try {
            val bytes = file.openRead().use { input ->
                val buffer = ByteArray(PrivateHistoryCodec.MAX_BYTES + 1)
                var used = 0
                while (used < buffer.size) {
                    val read = input.read(buffer, used, buffer.size - used)
                    if (read < 0) break
                    used += read
                }
                require(used <= PrivateHistoryCodec.MAX_BYTES)
                buffer.copyOf(used)
            }
            val snapshot = PrivateHistoryCodec.decrypt(bytes, key(create = false) ?: error("Key unavailable"))
            if (PrivateHistoryCodec.canOpen(snapshot, allowed, Instant.now())) snapshot
            else { clearLocked(); null }
        } catch (_: Exception) { clearLocked(); null }
    } }

    suspend fun clear() = withContext(Dispatchers.IO) { synchronized(lock) { clearLocked() } }

    private fun clearLocked() {
        // Delete the key as well, so any obsolete encrypted file is unusable.
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        keys.deleteEntry(alias)
        file.delete()
    }

    private fun key(create: Boolean, alias:String=this.alias): SecretKey? {
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keys.getKey(alias, null) as? SecretKey)?.let { return it }
        if (!create) return null
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build())
            generateKey()
        }
    }

    suspend fun progress(history:HealthHistory?=null): PersonalXp? = withContext(Dispatchers.IO) { synchronized(lock) {
        val previous=if(xpFile.baseFile.exists()) {
            require(xpFile.openRead().use { it.channel.size() } <= PersonalXp.MAX_BYTES)
            PersonalXp.decrypt(xpFile.readFully(),requireNotNull(key(false,xpAlias)))
        } else null
        if(history==null) return@synchronized previous
        val next=(previous ?: PersonalXp()).include(history)
        if(next!=previous) {
            val bytes=next.encrypt(requireNotNull(key(true,xpAlias)))
            val output=xpFile.startWrite()
            try { output.write(bytes); xpFile.finishWrite(output) }
            catch(e:Exception) { xpFile.failWrite(output);throw e }
        }
        if(next!=previous) revision.intValue++
        next
    } }

    suspend fun clearProgress() = withContext(Dispatchers.IO) { synchronized(lock) {
        KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.deleteEntry(xpAlias)
        consent.edit().clear().commit()
        calls.edit().clear().commit()
        xpFile.delete()
        revision.intValue++
        Unit
    } }

    companion object { private val lock = Any(); internal val revision=androidx.compose.runtime.mutableIntStateOf(0) }
}
