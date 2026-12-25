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

import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

internal class SessionStore private constructor(context:Context,name:String,private val alias:String,private val maxBytes:Int) {
    constructor(context:Context,oauth:Boolean=false):this(context,
        if(oauth) "google-login.bin" else "online-session.bin",
        if(oauth) "stride.google.pkce.v1" else "stride.auth.refresh.v1",16384)

    private val file=AtomicFile(File(context.applicationContext.noBackupFilesDir,name))
    suspend fun save(value:String) = withContext(Dispatchers.IO) { synchronized(lock) {
        val cipher=Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE,key(true))
        require(cipher.iv.size==12)
        val bytes=cipher.iv+cipher.doFinal(value.toByteArray())
        require(bytes.size<=maxBytes)
        val output=file.startWrite()
        try { output.write(bytes);file.finishWrite(output) }
        catch(e:Exception) { file.failWrite(output);throw e }
    } }
    suspend fun read():String? = withContext(Dispatchers.IO) { synchronized(lock) {
        if(!file.baseFile.exists()) return@synchronized null
        val bytes=file.readFully()
        require(bytes.size in 29..maxBytes)
        val cipher=Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE,key(false),GCMParameterSpec(128,bytes,0,12))
        String(cipher.doFinal(bytes,12,bytes.size-12),Charsets.UTF_8)
    } }
    suspend fun clear() = withContext(Dispatchers.IO) { synchronized(lock) {
        file.delete()
        KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.deleteEntry(alias)
    } }

    private fun key(create: Boolean): SecretKey? {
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

    companion object {
        private val lock = Any()
        fun workouts(ctx:Context,account:String?):SessionStore {
            val id=account?.let { java.util.UUID.fromString(it).toString() } ?: "local"
            return SessionStore(ctx,"workouts-$id.bin","stride.workouts.v1.$id",1024*1024)
        }
    }
}
