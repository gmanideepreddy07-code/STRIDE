package app.stride.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class RelayTest {
    @Test fun routesKeepTheOriginalDefaultAndFinishAtTheirDestination() {
        assertEquals(RelayRoute.Goa,RelayRoute.from(""))
        assertEquals("Pune",Relays.stop(5,5,RelayRoute.Pune))
        assertEquals("Chennai",Relays.stop(0,5,RelayRoute.Ooty))
        assertEquals("Ooty",Relays.stop(5,5,RelayRoute.Ooty))
    }
    private val start=LocalDate.of(2026,12,1)
    private fun relay(vararg mine:Int,plan:RelayPlan=RelayPlan(25,5,5000),finished:Boolean=false)=Relay("r","me",start,plan,false,
        listOf(Runner("me",true,finished,mine.map { start.plusDays(it.toLong()) }.toSet()),Runner("a",true,false,setOf(start)),Runner("b",false,false,emptySet())))
    private fun km(vararg days:Pair<Int,Long>)=days.associate { start.plusDays(it.first.toLong()) to it.second }
    @Test fun restDaysAlwaysFitTheLength() {
        assertEquals(20,RelayPlan(25,5).runs)
        for(days in RelayPlan.DAYS) for(rest in RelayPlan.restRange(days)) assertTrue(days-rest>=rest && rest>=1)
        assertEquals(RelayPlan(7,3),RelayPlan(30,15).lasting(7))
        assertEquals(RelayPlan(30,4),RelayPlan(7,1).lasting(99))
    }
    @Test fun onlyRealKilometresAreALeg() {
        val today=start.plusDays(3)
        assertEquals(listOf(start,today),Relays.ready(relay(),"me",km(-1 to 9000L,0 to 5000L,1 to 4999L,3 to 7200L,4 to 9000L),today))
        assertTrue(Relays.ready(relay(),"me",emptyMap(),today).isEmpty())
        assertTrue(Relays.ready(relay(),"b",km(0 to 9000L),today).isEmpty())
    }
    @Test fun aLegIsSentOnceAndNeverMoreThanAsked() {
        val short=RelayPlan(7,3,5000)
        val all=(0..6).map { it to 6000L }.toTypedArray()
        assertEquals(listOf(start.plusDays(1)),Relays.ready(relay(0,2,3,plan=short),"me",km(*all),start.plusDays(6)))
        assertTrue(Relays.ready(relay(0,1,2,3,plan=short,finished=true),"me",km(*all),start.plusDays(6)).isEmpty())
    }
    @Test fun joiningOnDayThreeLeavesFiveEligibleDaysAndNoSpareRest() {
        val days = (0L..6L).map { start.plusDays(it) }
        val meters = days.associateWith { 5000L }
        var runner = Runner("me", true, false, emptySet(), joinedDay = days[2])
        val relay = Relay("id", "friend", start, RelayPlan(7, 2, 5000), false, listOf(runner))
        assertEquals(days.drop(2), Relays.ready(relay, "me", meters, days.last()))
        for (day in days.drop(2)) {
            assertEquals(0, Relays.restLeft(relay, runner, day))
            val ready = Relays.ready(relay.copy(team = listOf(runner)), "me", meters, day)
            assertEquals(listOf(day), ready)
            runner = runner.copy(legs = runner.legs + ready)
            assertEquals(day == days.last(), runner.legs.size == relay.plan.runs)
        }
        assertEquals(0, Relays.restLeft(relay, runner, days.last().plusDays(1)))
    }

    @Test fun aDayAfterTheEndNeverCounts() {
        val short=RelayPlan(7,3,5000)
        assertTrue(Relays.ready(relay(plan=short),"me",km(7 to 9000L),start.plusDays(8)).isEmpty())
        assertNotNull(Relays.current(listOf(relay(plan=short)),"me",start.plusDays(8)))
        assertNull(Relays.current(listOf(relay(plan=short)),"me",start.plusDays(9)))
        assertNull(Relays.current(listOf(relay().copy(cancelled=true)),"me",start))
    }
    @Test fun todayIsNotARestDayUntilItIsOver() {
        val r=relay(0,2)
        assertEquals(5,Relays.restLeft(r,r.team[0],start))
        assertEquals(4,Relays.restLeft(r,r.team[0],start.plusDays(2)))
        assertEquals(4,Relays.restLeft(r,r.team[0],start.plusDays(3)))
        assertEquals(-1,Relays.restLeft(r,r.team[0],start.plusDays(8)))
    }
    @Test fun everyoneCountsTogetherAndGoaNeedsEveryLeg() {
        assertEquals(3,Relays.legs(relay(0,1)))
        assertEquals(40,Relays.goal(relay()))
        assertEquals("Hyderabad",Relays.stop(0,40))
        assertNotEquals("Goa",Relays.stop(39,40))
        assertEquals("Goa",Relays.stop(40,40))
    }
    @Test fun twoAppsSavingOneRunCountOnce() {
        assertEquals(listOf(0L to 30L,40L to 50L),ComparisonMath.merged(listOf(40L to 50L,10L to 30L,0L to 20L,12L to 15L)))
    }
    @Test fun anInvitationWaitsApart() {
        assertEquals(1,Relays.invites(listOf(relay()),"b").size)
        assertNull(Relays.current(listOf(relay()),"b",start))
    }
}
