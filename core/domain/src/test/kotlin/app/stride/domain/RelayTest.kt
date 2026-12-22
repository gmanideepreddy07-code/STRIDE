package app.stride.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class RelayTest {
    private val today=LocalDate.of(2026,12,22)
    private val relay=Relay(6,emptyList(),emptySet(),emptyList())
    private fun usual(value:Long)=(1L..14L).associate { today.minusDays(it) to value }
    @Test fun anOrdinaryDayIsEnoughForAnyone() {
        assertEquals(today,Relays.ready(relay.copy(mine=setOf(today.minusDays(1))),usual(2000)+(today to 2000L),emptyMap(),today))
        assertEquals(today,Relays.ready(relay.copy(mine=setOf(today.minusDays(1))),usual(15000)+(today to 15000L),emptyMap(),today))
        assertNull(Relays.ready(relay.copy(mine=setOf(today.minusDays(1))),usual(15000)+(today to 2000L),emptyMap(),today))
    }
    @Test fun sleepCountsAsMuchAsSteps() {
        assertEquals(today,Relays.ready(relay,emptyMap(),usual(420)+(today to 430L),today))
    }
    @Test fun aNewPersonCanJoinOnTheFirstDay() {
        assertEquals(today,Relays.ready(relay,mapOf(today to 300L),emptyMap(),today))
        assertNull(Relays.ready(relay,mapOf(today to 0L),emptyMap(),today))
        assertNull(Relays.ready(relay,emptyMap(),emptyMap(),today))
    }
    @Test fun aLateSyncCanStillPassYesterdaysBatonOnce() {
        val steps=usual(5000)
        assertEquals(today.minusDays(1),Relays.ready(relay,steps,emptyMap(),today))
        assertNull(Relays.ready(relay.copy(mine=setOf(today.minusDays(1))),steps,emptyMap(),today))
        assertNull(Relays.ready(relay,steps-today.minusDays(1),emptyMap(),today))
    }
    @Test fun theBatonOnlyArrivesWhenEveryLegIsRun() {
        for(goal in 6..15) {
            assertEquals("Hyderabad",Relays.stop(0,goal))
            assertNotEquals("Goa",Relays.stop(goal-1,goal))
            assertEquals("Goa",Relays.stop(goal,goal))
            assertEquals("Goa",Relays.stop(goal+9,goal))
        }
        assertEquals(1f,Relays.fraction(20,15))
    }
}
