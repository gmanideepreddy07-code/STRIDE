package app.stride.domain

import java.io.*
import java.time.*
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Versioned, bounded format. Null and recorded zero remain distinct. */
object PrivateHistoryCodec {
    const val MAX_BYTES = 16384
    private val aad = "STRIDE/private-history/v1".toByteArray(Charsets.UTF_8)

    fun encode(history: HealthHistory): ByteArray {
        validate(history)
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { out ->
            out.writeInt(1)
            out.writeUTF(history.readAt.toString())
            out.writeUTF(history.zone.id)
            out.writeInt(history.allowed.fold(0) { bits, metric -> bits or (1 shl metric.ordinal) })
            out.writeInt(history.days.size)
            history.days.forEach { day ->
                out.writeLong(day.date.toEpochDay())
                HealthMetric.entries.forEach { out.writeLong(day.values[it] ?: -1L) }
            }
        }
        return bytes.toByteArray().also { require(it.size <= MAX_BYTES) }
    }

    fun decode(bytes: ByteArray): HealthHistory {
        require(bytes.size in 1..MAX_BYTES)
        return DataInputStream(ByteArrayInputStream(bytes)).use { input ->
            require(input.readInt() == 1)
            val readAt = Instant.parse(input.readUTF())
            val zone = ZoneId.of(input.readUTF())
            val bits = input.readInt()
            require(bits in 1 until (1 shl HealthMetric.entries.size))
            val allowed = HealthMetric.entries.filter { bits and (1 shl it.ordinal) != 0 }.toSet()
            val count = input.readInt().also { require(it in 1..30) }
            val days = List(count) {
                val date = LocalDate.ofEpochDay(input.readLong())
                val values = HealthMetric.entries.associateWith {
                    val value = input.readLong()
                    require(value >= -1L)
                    value.takeUnless { it == -1L }
                }
                require(values.filterKeys { it !in allowed }.values.all { it == null })
                HealthDay(date, values.filterKeys { it in allowed })
            }
            require(input.available() == 0)
            HealthHistory(days, allowed, readAt, zone).also(::validate)
        }
    }

    fun canOpen(history: HealthHistory, allowed: Set<HealthMetric>, now: Instant): Boolean =
        allowed.containsAll(history.allowed) && !history.readAt.isAfter(now) &&
            now.isBefore(history.readAt.plus(Duration.ofDays(30)))

    fun encrypt(history: HealthHistory, key: SecretKey): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        cipher.updateAAD(aad)
        require(cipher.iv.size == 12)
        val plain = encode(history)
        return try { byteArrayOf(1) + cipher.iv + cipher.doFinal(plain) } finally { plain.fill(0) }
    }

    fun decrypt(bytes: ByteArray, key: SecretKey): HealthHistory {
        require(bytes.size in 30..MAX_BYTES && bytes[0] == 1.toByte())
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, bytes.copyOfRange(1, 13)))
        cipher.updateAAD(aad)
        val plain = cipher.doFinal(bytes.copyOfRange(13, bytes.size))
        return try { decode(plain) } finally { plain.fill(0) }
    }

    private fun validate(history: HealthHistory) {
        require(history.days.size in 1..30 && history.allowed.isNotEmpty())
        require(history.days.zipWithNext().all { (a, b) -> a.date.plusDays(1) == b.date })
        require(history.days.last().date == history.readAt.atZone(history.zone).toLocalDate())
        history.days.forEach { day ->
            require(history.allowed.containsAll(day.values.keys))
            require(day.values.values.all { it == null || it >= 0 })
        }
        history.allowed.forEach { history.total(it) } // reject overflowing totals
    }
}
