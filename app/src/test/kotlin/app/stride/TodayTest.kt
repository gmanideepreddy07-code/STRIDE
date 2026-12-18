package app.stride

import app.stride.design.StrideTheme
import org.junit.Assert.*
import org.junit.Test

class TodayTest {
    @Test fun sharesFullDaysAndKeepsPrivateStatsHome() {
        val end=java.time.LocalDate.of(2026,12,16)
        val days=mapOf("steps" to mapOf(end.plusDays(1) to 9000L,end to 4000L,end.minusDays(29) to 6000L),"weight" to mapOf(end to 71000L),"calories" to mapOf(end to 2000L))
        val sent=shareValues(days,app.stride.domain.PersonalXp(setOf(end)),end)
        assertEquals(setOf("steps","xp"),sent.map { it.metric }.toSet())
        assertEquals(mapOf(1 to 4000,7 to 4000,30 to 5000),sent.filter { it.metric=="steps" }.associate { it.days to it.value })
    }
    @Test fun sharingCheckNamesTheMissingSide() {
        cloudStats.flatMap { it.codes }.forEach { assertTrue(it,statName(it).isNotBlank()) }
        val end=java.time.LocalDate.of(2026,12,16)
        val mine=app.stride.domain.SharedAverage("steps",7,"2026-12-16",7123,7)
        val theirs=mine.copy(self=false)
        assertEquals(true,friendStep("Maya",listOf(mine,theirs),false,end).ok)
        assertNull(friendStep("Maya",listOf(mine,theirs.copy(date="2026-12-14")),false,end).ok)
        assertEquals(false,friendStep("Maya",listOf(mine),false,end).ok)
        assertTrue("nothing from them" in friendStep("Maya",listOf(mine),false,end).detail)
        assertEquals(false,friendStep("Maya",null,false,end).ok)
        assertFalse("7123" in friendStep("Maya",listOf(mine,theirs),false,end).detail)
    }
    @Test fun googleWinsForStatsItHas() {
        val day=java.time.LocalDate.of(2026,12,16)
        val merged=preferCloud(mapOf("pulse" to mapOf(day to 60L),"hrv" to emptyMap()),mapOf("pulse" to mapOf(day to 70L,day.minusDays(1) to 71L),"hrv" to mapOf(day to 40L)))
        assertEquals(mapOf(day to 60L),merged["pulse"]);assertEquals(mapOf(day to 40L),merged["hrv"])
    }
    @Test fun invitesShowOnlyWhatNeedsMyAnswer() {
        val now=java.time.Instant.parse("2026-12-17T10:00:00Z")
        fun duel(host:String,guest:String,status:String,days:Long)=FriendDuel("d",host,guest,"activity",status,now.minus(java.time.Duration.ofDays(days)))
        val list=invites("me",listOf(OnlineRequest("1","a","me","pending"),OnlineRequest("2","me","b","pending")),
            listOf(duel("a","me","pending",1),duel("a","me","pending",8),duel("me","a","pending",1),duel("a","me","accepted",1)),mapOf("a" to "Maya · @maya_1"),now)
        assertEquals(listOf("Maya wants to be friends","Maya challenged you"),list.map { it.title })
        assertTrue(invites(null,emptyList(),emptyList(),emptyMap(),now).isEmpty())
    }
    private val sleep=420L..480L
    private val steps=7000L..9000L
    @Test fun daySentenceNeverJudgesTodaysSteps() {
        assertEquals("You slept about as usual, with 1,200 steps so far.",daySentence(450,1200,sleep,steps,true))
        assertEquals("You slept less than usual and walked more than usual.",daySentence(300,12000,sleep,steps,false))
    }
    @Test fun missingIsNotZero() {
        assertEquals("You walked 0 steps.",daySentence(null,0,null,null,false))
        assertEquals("Nothing was recorded this day.",daySentence(null,null,sleep,steps,false))
        assertEquals("You slept 7h 5m.",daySentence(425,null,null,steps,false))
    }
    @Test fun scaleGrowsInsteadOfClipping() {
        assertEquals(0f,scaleOf("steps",listOf(0,15000)).at(0))
        assertEquals(1f,scaleOf("steps",listOf(0,15000)).at(15000))
        assertEquals(.5f,scaleOf("sleep",listOf(450)).at(450))
    }
    @Test fun axisHasRoundReadableSteps() {
        assertEquals(listOf(360L,420L,480L,540L),ticks("sleep",360f..540f).filter { it%60==0L })
        assertEquals(listOf("2k","4k","6k","8k","10k","12k"),ticks("steps",2000f..12000f).map { tickLabel("steps",it) })
        for(top in listOf(1f,7f,60f,1400f,99999f)) assertTrue(ticks("xp",0f..top).size in 2..6)
    }
    @Test fun oldThemesKeepTheirBrightness() {
        assertEquals(StrideTheme.Phone,StrideTheme.restore(null))
        assertEquals(StrideTheme.Light,StrideTheme.restore("Apple"))
        assertEquals(StrideTheme.Dark,StrideTheme.restore("Midnight"))
        StrideTheme.entries.forEach { assertEquals(it,StrideTheme.restore(it.name)) }
    }
}
