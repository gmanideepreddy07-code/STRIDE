package app.stride.domain

import org.junit.Assert.*
import org.junit.Test

class FriendBoardTest {
    @Test fun leadSentence() {
        val people=listOf("You","Maya","Alex","Noah")
        assertEquals("Maya leads you by one day",FriendBoard.lead(people,listOf(250,300,250,null)))
        assertEquals("Maya and Alex lead you by 2 days",FriendBoard.lead(people,listOf(200,300,300,50)))
        assertEquals("3 friends lead you by one day",FriendBoard.lead(people,listOf(0,50,50,50)))
        assertEquals("You’re in the lead",FriendBoard.lead(people,listOf(300,250,null,null)))
        assertEquals("You share the lead",FriendBoard.lead(people,listOf(300,300,null,null)))
        assertEquals("Maya leads with 6 days",FriendBoard.lead(people,listOf(null,300,250,null)))
        assertEquals("You saved one day of the last 7",FriendBoard.lead(people,listOf(50,null,null,null)))
        assertEquals("Save a day to leave the start line",FriendBoard.lead(people,List(4) { null }))
    }
    @Test fun duplicateNamesUseUniqueHandlesAcrossPages() {
        assertEquals(listOf("You","@sam1","Maya","@me2","@sam2"),FriendBoard.displayNames(
            listOf("You","Sam · @sam1","Maya · @maya","You · @me2","SAM · @sam2")))
    }
    @Test fun inviteValidation() {
        assertEquals("amy_2",FriendBoard.inviteId("stride://app/invite/Amy_2"))
        assertEquals("amy_2",FriendBoard.inviteId("@Amy_2"))
        assertEquals("amy_2",FriendBoard.inviteId("https://gmanideepreddy07-code.github.io/STRIDE-updates/#invite=amy_2"))
        assertEquals("amy_2",FriendBoard.inviteId("Compare with me on STRIDE · @amy_2\nhttps://gmanideepreddy07-code.github.io/STRIDE-updates/#invite=amy_2\nIf the link doesn’t open, paste my ID in Compare."))
        assertNull(FriendBoard.inviteId("hello https://example.org/STRIDE-updates/#invite=amy_2"))
        listOf("a","a/b","x".repeat(25),"amy?send=1","https://example.org").forEach { assertNull(FriendBoard.inviteId(it)) }
    }
    @Test fun earnedDaysOnly() {
        val end=java.time.LocalDate.of(2026,12,13)
        val xp=PersonalXp(setOf(end.minusDays(6),end.minusDays(7),end.plusDays(1)))
        assertNull(FriendBoard.xpSummary(xp,1,end))
        assertEquals(SharedAverage("xp",7,end.toString(),50,1),FriendBoard.xpSummary(xp,7,end))
        assertEquals(100,FriendBoard.xpSummary(xp,30,end)?.value)
    }
    @Test fun sharedFirstAndMissing() {
        assertEquals(listOf(3,1,null,1,4),FriendBoard.xpPlaces(listOf(50,100,null,100,0)))
    }
    @Test fun noScoresNoWinner() {
        assertEquals(listOf<Int?>(null,null),FriendBoard.xpPlaces(listOf(null,null)))
    }
    private val row=SharedAverage("sleep",7,"2026-12-12",450,6,false)
    private fun match(data:Map<String,List<SharedAverage>>) =
        FriendBoard.matching(listOf("a","b","c"),data,"sleep",7,row.date)

    @Test fun showsEveryoneWithoutRanking() {
        val got=match(mapOf("a" to listOf(row),"b" to listOf(row.copy(value=510))))
        assertEquals(listOf(450,510,null),got.values.map { it?.value })
    }
    @Test fun excludesOwnAndOtherWindows() {
        val got=match(mapOf("a" to listOf(row.copy(self=true),row.copy(date="2026-12-11")),
            "b" to listOf(row.copy(days=30),row.copy(metric="pulse"))))
        assertTrue(got.values.all { it==null })
    }
    @Test fun everyoneIncludesFriendsWhosePeriodEndsOnAnotherDay() {
        val end=java.time.LocalDate.of(2026,12,14)
        fun on(date:String)=listOf(row.copy(date=date),row.copy(self=true,date="2026-12-14",value=1))
        val got=FriendBoard.recent(listOf("a","b","c","d"),mapOf("a" to on("2026-12-14"),"b" to on("2026-12-12"),"c" to on("2026-12-06"),"d" to on("2026-12-15")),"sleep",7,end)
        assertEquals(listOf("2026-12-14","2026-12-12",null,"2026-12-15"),got.values.map { it?.date })
        assertTrue(got.values.filterNotNull().all { it.value==450 })
    }
    @Test fun unlinkedPeersDisappear() {
        assertFalse(match(mapOf("other" to listOf(row))).containsKey("other"))
    }
    @Test fun zeroIsAReading() {
        assertEquals(0,match(mapOf("a" to listOf(row.copy(value=0))))["a"]?.value)
    }
    @Test fun recipientsAreExplicitAndStillConnected() {
        assertEquals(listOf("b"),FriendBoard.recipients(listOf("b","b","old"),listOf("a","b")))
        assertTrue(FriendBoard.recipients(emptyList(),listOf("a")).isEmpty())
    }
}
