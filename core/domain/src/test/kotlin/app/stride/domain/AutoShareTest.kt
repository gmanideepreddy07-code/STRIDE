package app.stride.domain

import org.junit.Assert.*
import org.junit.Test

class AutoShareTest {
    private val sample=SharedAverage("steps",7,"2026-12-13",7100,6)
    private val friends=listOf("a","b","a")
    @Test fun skipsIdenticalSharesAndNeverSendsToFormerFriends() {
        val board=mapOf("a" to listOf(sample),"b" to listOf(sample.copy(self=false)),"old" to emptyList())
        assertEquals(listOf("b"),AutoShare.targets(sample,friends,board))
        assertEquals(listOf("a","b"),AutoShare.targets(sample.copy(value=7200),friends,board))
    }
    @Test fun refusesMissingAndOtherPeoplesData() {
        for(s in listOf(sample.copy(self=false),sample.copy(samples=0),sample.copy(samples=8),sample.copy(days=2)))
            assertTrue(AutoShare.targets(s,friends,emptyMap()).isEmpty())
    }
}
