package app.stride.domain

import org.junit.Assert.*
import org.junit.Test

class ProgressionTest {
    @Test fun boundaries() {
        assertEquals(1, Progression.level(0))
        assertEquals(1, Progression.level(499))
        assertEquals(2, Progression.level(500))
        assertEquals(3, Progression.level(1050))
        for (level in 2..1000) {
            assertEquals(level, Progression.level(Progression.threshold(level)))
            assertEquals(level - 1, Progression.level(Progression.threshold(level) - 1))
        }
    }
    @Test fun demoStartsWithoutUnearnedXp() {
        assertEquals(0L, DemoSeed.initialXp)
        assertEquals(1, Progression.level(DemoSeed.initialXp))
    }
    @Test fun allPillarsReceiveEqualParticipationRewards() {
        assertEquals(3, DemoSeed.quests.map { it.pillar }.toSet().size)
        assertEquals(setOf(50L), DemoSeed.quests.map { it.xp }.toSet())
    }
    @Test fun largeBalancesRemainSafe() {
        val level = Progression.level(Long.MAX_VALUE)
        assertTrue(Progression.threshold(level) <= Long.MAX_VALUE)
        assertTrue(runCatching { Progression.threshold(level + 1) }.isFailure)
    }
    @Test(expected = IllegalArgumentException::class) fun negativeBalanceRejected() { Progression.level(-1) }
}
