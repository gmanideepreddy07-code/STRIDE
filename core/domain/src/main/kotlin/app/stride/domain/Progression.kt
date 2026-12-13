package app.stride.domain

/** Level thresholds are independent of physiological scores. */
object Progression {
    const val proposedMilestone = 8_250L
    fun threshold(level: Int): Long {
        require(level >= 1)
        val n = level.toLong() - 1
        return Math.addExact(Math.multiplyExact(500L, n), Math.multiplyExact(25L, Math.multiplyExact(n, n - 1)))
    }
    fun level(xp: Long): Int {
        require(xp >= 0)
        var low = 1
        var high = Int.MAX_VALUE // checked arithmetic rejects thresholds outside Long range
        while (low < high) {
            val mid = low + (high - low + 1) / 2
            val required = try { threshold(mid) } catch (_: ArithmeticException) { Long.MAX_VALUE }
            if (required <= xp && runCatching { threshold(mid) }.isSuccess) low = mid else high = mid - 1
        }
        return low
    }
    fun rank(level: Int): String = when {
        level >= 100 -> "Legend"
        level >= 75 -> "Champion"
        level >= 50 -> "Master"
        level >= 40 -> "Elite"
        level >= 30 -> "Vanguard"
        level >= 20 -> "Pathfinder"
        level >= 10 -> "Explorer"
        else -> "Rookie"
    }
}

enum class Pillar { Activity, Sleep, Recovery }
data class Quest(val id: String, val title: String, val description: String, val pillar: Pillar, val xp: Long = 50)
object DemoSeed {
    const val initialXp = 0L
    val quests = listOf(
        Quest("explore", "Find a little wonder", "Join now; eligible imported activity will determine rewards. Any pace, any duration.", Pillar.Activity),
        Quest("unwind", "Make room to unwind", "Join now; an eligible imported sleep session will determine rewards. No sleep-score target.", Pillar.Sleep),
        Quest("reset", "Rest is part of the story", "A rest day belongs here. Recovery scoring is pending; no physiological score targets.", Pillar.Recovery)
    )

}
