package app.stride.domain
import org.junit.Assert.*
import org.junit.Test

class ComparisonMathTest {
    @Test fun overlapAndMidnight() {
        assertEquals(2L,ComparisonMath.stageMinutes(listOf(-40000L to 80000L,30000L to 150000L),0,120000))
        assertNull(ComparisonMath.stageMinutes(emptyList(),0,120000))
    }
    @Test fun gapsAreMissing() {
        assertNull(ComparisonMath.heart(listOf(0L to 130L,90000L to 160L),"load"))
    }
    @Test fun zonesAndWeights() {
        val rows=listOf(0L to 100L,60000L to 140L,120000L to 180L)
        assertEquals(4L,ComparisonMath.heart(rows,"load"))
        assertEquals(1L,ComparisonMath.heart(rows,"z3"))
        assertEquals(0L,ComparisonMath.heart(rows,"z4"))
    }
}
