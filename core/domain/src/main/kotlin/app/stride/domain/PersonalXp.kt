package app.stride.domain

import java.time.LocalDate
import java.time.YearMonth
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import java.nio.ByteBuffer

/** Device-only. This format cannot be submitted as a verified reward. */
data class PersonalXp(val dates:Set<LocalDate> = emptySet()) {
    val total get() = dates.size * DAILY
    val level get() = Progression.level(total)
    fun month(month:YearMonth) = dates.count { YearMonth.from(it)==month } * DAILY

    fun include(history:HealthHistory):PersonalXp {
        val today=history.readAt.atZone(history.zone).toLocalDate()
        return PersonalXp(dates + history.days.filter { day ->
            day.date in today.minusDays(29)..today && history.allowed.any { (day.values[it] ?: 0L)>0L }
        }.map { it.date })
    }

    fun encrypt(key:SecretKey):ByteArray {
        require(dates.size<=MAX)
        val plain=ByteBuffer.allocate(dates.size*8)
        dates.sorted().forEach { plain.putLong(it.toEpochDay()) }
        val cipher=Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE,key)
        require(cipher.iv.size==12)
        cipher.updateAAD(aad)
        return cipher.iv+cipher.doFinal(plain.array())
    }

    companion object {
        const val DAILY=50L
        private const val MAX=100000
        const val MAX_BYTES=MAX*8+28
        private val aad="STRIDE/personal-xp/v1".toByteArray()
        fun decrypt(bytes:ByteArray,key:SecretKey):PersonalXp {
            require(bytes.size in 28..MAX_BYTES && (bytes.size-28)%8==0)
            val cipher=Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE,key,GCMParameterSpec(128,bytes,0,12))
            cipher.updateAAD(aad)
            val data=ByteBuffer.wrap(cipher.doFinal(bytes,12,bytes.size-12))
            return PersonalXp(buildSet { while(data.hasRemaining()) add(LocalDate.ofEpochDay(data.long)) })
        }
    }
}
