package app.stride.domain
import org.junit.Assert.*
import org.junit.Test

class TasksTest {
    @Test fun searchSupportsOldNames() {
        assertEquals("challenges",Tasks.find("leaderboard").first().route)
        assertTrue(Tasks.all.none { it.route in listOf("groups","cupRooms") })
    }
    @Test fun searchAcceptsPartialAndReorderedTerms() {
        assertEquals("appearance",Tasks.find(" THEME change ").first().route)
        assertTrue(Tasks.find("xp sleep").any { it.route=="compete" })
    }
    @Test fun allDestinationsAreDistinct() {
        assertEquals(Tasks.all,Tasks.find(""))
        assertEquals(Tasks.all.size,Tasks.all.map { it.route }.distinct().size)
    }
    @Test fun routeRequestInbox() { assertEquals("requests", Tasks.find("friend request").first().route) }
    @Test fun oldNamesOpenCurrentPages() {
        assertEquals("profile/account", Tasks.find("profile").first().route)
        assertEquals("challengeDuels", Tasks.find("duel").first().route)
    }
    @Test fun noUnexpectedFallback() { assertTrue(Tasks.find("zzzzz").isEmpty()) }
}
