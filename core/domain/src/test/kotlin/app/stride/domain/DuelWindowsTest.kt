package app.stride.domain
import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class DuelWindowsTest {
    private val start=Instant.parse("2026-12-13T12:42:00Z")
    @Test fun boundariesExcludeBeforeAndAfter() {
        for(offset in listOf(-1L,0L,604800L,604801L))
            assertTrue(DuelWindows.available(start,start.plusSeconds(offset)).isEmpty())
    }
    @Test fun sevenNonOverlappingWindowsClipToday() {
        val now=start.plusSeconds(604799)
        val days=DuelWindows.available(start,now)
        assertEquals(7,days.size)
        assertEquals(start,days.first().first)
        assertEquals(now,days.last().second)
        assertTrue(days.zipWithNext().all { (a,b)->a.second==b.first })
        assertEquals(1,DuelWindows.available(start,start.plusSeconds(86400)).size)
    }
}
