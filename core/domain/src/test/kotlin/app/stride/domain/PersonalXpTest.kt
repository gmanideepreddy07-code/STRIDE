package app.stride.domain

import org.junit.Assert.*
import org.junit.Test
import java.time.*
import javax.crypto.KeyGenerator

class PersonalXpTest {
    private val now=Instant.parse("2026-12-01T01:00:00Z")
    private val today=LocalDate.parse("2026-12-01")
    private fun day(age:Long,steps:Long?,sleep:Long?)=HealthDay(today.minusDays(age),mapOf(HealthMetric.Steps to steps, HealthMetric.SleepMinutes to sleep))
    private fun history(vararg days:HealthDay)=HealthHistory(days.toList(),HealthMetric.entries.toSet(),now,ZoneOffset.UTC)
    @Test fun capsAndDeduplicatesAcrossImports() {
        val first=history(day(0,10000,400),day(1,null,1))
        val result=PersonalXp().include(first).include(first).include(history(day(1,1,null)))
        assertEquals(100L,result.total)
        assertEquals(50L,result.month(YearMonth.of(2026,12)))
    }
    @Test fun noAwardForMissingZeroFutureOrOld() {
        assertEquals(0L,PersonalXp().include(history(day(0,0,null),day(-1,1,2),day(30,1,1))).total)
    }
    @Test fun revokedMetricsIgnoredAndRestPreservesProgress() {
        val past=PersonalXp(setOf(today.minusDays(1)))
        assertEquals(past,past.include(history(day(0,1,1)).copy(allowed=emptySet())))
        assertEquals(past,past.include(history(day(0,null,0))))
    }
    @Test fun usesLevelFormula() {
        assertEquals(2,PersonalXp().include(history(*(0L..9L).map {day(it,1,null)}.toTypedArray())).level)
    }
    @Test fun authenticatedRoundTripAndTamperDetection() {
        val key=KeyGenerator.getInstance("AES").generateKey()
        val xp=PersonalXp(setOf(today))
        val bytes=xp.encrypt(key)
        assertEquals(xp,PersonalXp.decrypt(bytes,key))
        bytes[13]=(bytes[13].toInt() xor 1).toByte()
        assertTrue(runCatching {PersonalXp.decrypt(bytes,key)}.isFailure)
    }
}
