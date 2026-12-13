package app.stride.domain

import org.junit.Assert.*
import org.junit.Test
import java.time.*
import javax.crypto.KeyGenerator

class PrivateHistoryCodecTest {
    private val now = Instant.parse("2026-12-12T12:00:00Z")
    private fun sample() = HealthHistory(listOf(
        HealthDay(LocalDate.parse("2026-12-11"), mapOf(HealthMetric.Steps to null)),
        HealthDay(LocalDate.parse("2026-12-12"), mapOf(HealthMetric.Steps to 0L))
    ), setOf(HealthMetric.Steps), now, ZoneId.of("UTC"))
    private fun key() = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    @Test fun roundTripPreservesMissingZeroScopeAndTime() {
        assertEquals(sample(), PrivateHistoryCodec.decode(PrivateHistoryCodec.encode(sample())))
    }
    @Test fun encryptionUsesDifferentNoncesAndAuthenticates() {
        val key = key()
        val a = PrivateHistoryCodec.encrypt(sample(), key)
        val b = PrivateHistoryCodec.encrypt(sample(), key)
        assertFalse(a.contentEquals(b))
        assertEquals(sample(), PrivateHistoryCodec.decrypt(a, key))
        a[a.lastIndex] = (a.last().toInt() xor 1).toByte()
        assertThrows(Exception::class.java) { PrivateHistoryCodec.decrypt(a, key) }
        assertThrows(Exception::class.java) { PrivateHistoryCodec.decrypt(b, key()) }
    }
    @Test fun scopeRevocationAndExpiryDenySavedHistory() {
        assertTrue(PrivateHistoryCodec.canOpen(sample(), setOf(HealthMetric.Steps), now))
        assertFalse(PrivateHistoryCodec.canOpen(sample(), emptySet(), now))
        assertFalse(PrivateHistoryCodec.canOpen(sample(), setOf(HealthMetric.Steps), now.plus(Duration.ofDays(30))))
        assertFalse(PrivateHistoryCodec.canOpen(sample(), setOf(HealthMetric.Steps), now.minusSeconds(1)))
    }
    @Test fun invalidOversizedAndTrailingPayloadsAreRejected() {
        assertThrows(Exception::class.java) { PrivateHistoryCodec.decode(ByteArray(PrivateHistoryCodec.MAX_BYTES + 1)) }
        assertThrows(Exception::class.java) { PrivateHistoryCodec.decode(PrivateHistoryCodec.encode(sample()) + 0.toByte()) }
        assertThrows(Exception::class.java) { PrivateHistoryCodec.encode(sample().copy(days=emptyList())) }
        assertThrows(Exception::class.java) { PrivateHistoryCodec.encode(sample().copy(days=sample().days.reversed())) }
        assertThrows(Exception::class.java) { PrivateHistoryCodec.encode(sample().copy(allowed=emptySet())) }
    }
}
