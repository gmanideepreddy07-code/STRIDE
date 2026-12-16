package app.stride

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

internal object GoogleFlow {
    const val redirect="app.stride.demo://login/google"
    private fun encode(bytes:ByteArray)=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    fun verifier()=encode(ByteArray(32).also { SecureRandom().nextBytes(it) })
    fun challenge(value:String)=encode(MessageDigest.getInstance("SHA-256").digest(value.toByteArray()))
    fun fresh(saved:String,now:Long):Boolean {
        val start=saved.substringBefore('|').toLongOrNull() ?: return false
        return now-start in 0L..600000L && saved.substringAfter('|',"").length==43
    }
}
