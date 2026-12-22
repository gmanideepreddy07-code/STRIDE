package app.stride

import app.stride.design.StrideTheme
import org.junit.Assert.*
import org.junit.Test

class TodayTest {
    @Test fun favouriteKeepsTheRightFriendAndNeverDuplicates() {
        assertEquals(listOf(6,1,2,3),homeOrder(6,6,false))
        assertEquals(listOf(6,1,2,3,4,5),homeOrder(6,6,true))
        assertEquals(listOf(1,2),homeOrder(2,6,false))
        assertEquals(listOf(1,2,3,4),homeOrder(6,0,false))
        assertTrue(homeOrder(0,1,true).isEmpty())
    }
    @Test fun onlySupportedPeriodsAreRestored() {
        listOf(1,7,30).forEach { assertEquals(it,homePeriod(it)) }
        listOf(-1,0,14,31).forEach { assertEquals(7,homePeriod(it)) }
    }
    @Test fun successfulCheckShowsDateAfterMidnightAndPartialReadsNeverClaimSuccess() {
        val now=java.time.LocalDate.of(2026,12,13)
        fun status(offset:Long=0,failed:Boolean=false,busy:Boolean=false)=homeChecked(now,
            Lanes(listOf("You","Kai"),listOf("a"),board=mapOf("a" to emptyList()),
                checked=now.plusDays(offset).atTime(9,42),loading=busy,unavailable=if(failed) setOf("a") else emptySet()))
        assertEquals("Checked 09:42",status())
        assertNotEquals(status(),status(-1))
        assertEquals("Some results unavailable",status(failed=true))
        assertEquals("Checking friends…",status(failed=true,busy=true))
    }

    @Test fun homeKeepsRecentFriendsAndNeverMixesDates() {
        assertEquals(listOf("load","sleep","steps"),homeCodes)
        val end=java.time.LocalDate.of(2026,12,12)
        val valid=app.stride.domain.SharedAverage("steps",7,end.toString(),0,7,false)
        val ids=listOf("a","b","c","d","e")
        val lanes=Lanes(listOf("You")+ids,ids,
            board=ids.zip(listOf(valid,valid.copy(self=true),valid.copy(date="2026-12-11"),valid,valid.copy(metric="sleep"))).associate { it.first to listOf(it.second) },
            unavailable=setOf("d"))
        assertEquals(listOf(valid,null,valid.copy(date="2026-12-11"),null,null),homePeers(lanes,"steps",7,end))
        assertTrue(homePeers(lanes,"steps",7,end.plusDays(8)).all { it==null })
        assertEquals("Different dates",homeGap(valid.copy(self=true),valid.copy(date="2026-12-11")))
        assertTrue(homePeers(lanes,"steps",1,end).all { it==null })
        assertEquals("Same result",homeGap(valid.copy(self=true),valid))
        assertEquals("No matching result",homeGap(valid,null))
        assertEquals("Incomplete days",homeGap(valid.copy(self=true),valid.copy(samples=6)))
    }
    @Test fun homeBarsKeepMissingApartFromZero() {
        assertNull(comparisonFraction(null,200))
        assertEquals(0f,comparisonFraction(0,0))
        assertEquals(.5f,comparisonFraction(100,200))
    }
    @Test fun loadUsesSevenCompleteDaysAcrossYearBoundary() {
        val date=java.time.LocalDate.of(2027,1,3)
        val week=loadWeek(date)
        assertEquals("load",metrics[loadIndex].first)
        assertEquals(7,week.distinct().size)
        assertEquals(java.time.LocalDate.of(2026,12,27),week.first())
        assertEquals(date.minusDays(1),week.last())
        assertFalse(date in week)
    }
    @Test fun stepRingKeepsMissingSeparateAndCapsTheDrawingOnly() {
        assertNull(stepFraction(null,10000))
        assertNull(stepFraction(-1,10000))
        assertNull(stepFraction(10,0))
        assertEquals(0f,stepFraction(0,10000))
        assertEquals(.5f,stepFraction(5000,10000))
        assertEquals(1f,stepFraction(20000,10000))
    }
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
        assertNull(friendStep("Maya",listOf(mine),false,end).ok)
        assertTrue("No results from them" in friendStep("Maya",listOf(mine),false,end).detail)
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
        assertEquals(listOf("1","d"),list.map { it.id })
        assertTrue(list.all { it.route in ChallengeAlerts.routes })
        val day=java.time.LocalDate.of(2026,12,17)
        val sent=app.stride.domain.EveryoneChallenge("c","a",app.stride.domain.ChallengeKind.Distance,5000,day,emptyList())
        assertEquals(listOf("Maya challenged everyone: 5 km"),invites("me",emptyList(),emptyList(),mapOf("a" to "Maya · @maya_1"),now,listOf(sent,sent.copy(creator="me"),sent.copy(finished=listOf("me"))),day).map { it.title })
        assertTrue(invites(null,emptyList(),emptyList(),emptyMap(),now).isEmpty())
    }
    @Test fun dismissedPromptReopensOnlyOnAnExplicitRequest() {
        assertTrue(showSharingPrompt(null,false,false))
        assertFalse(showSharingPrompt(null,true,false))
        assertTrue(showSharingPrompt(null,true,true))
        assertFalse(showSharingPrompt(false,false,false))
        assertTrue(showSharingPrompt(false,true,true))
        assertFalse(showSharingPrompt(true,false,true))
    }
    @Test fun missingResultsAreNotConnectionFailures() {
        val end=java.time.LocalDate.of(2026,12,16)
        val theirs=app.stride.domain.SharedAverage("steps",7,"2026-12-15",7123,7,false)
        for(rows in listOf(emptyList(),listOf(theirs))) {
            val step=friendStep("Alex",rows,false,end)
            assertNull(step.ok)
            assertEquals("Waiting",step.idle)
        }
        assertNull(friendStep("Alex",null,true,end).ok)
        assertEquals(false,friendStep("Alex",null,false,end).ok)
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
