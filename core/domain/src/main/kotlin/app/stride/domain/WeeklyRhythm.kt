package app.stride.domain

import java.time.LocalDate

data class WeekLog(val monday:LocalDate,val logged:Set<LocalDate>) {
    val days get()=logged.size
    val points get()=days*PersonalXp.DAILY
}

object WeeklyRhythm {
    fun history(dates:Set<LocalDate>,today:LocalDate):List<WeekLog> {
        val start=today.minusDays(today.dayOfWeek.value-1L)
        return List(6) { offset ->
            val monday=start.minusWeeks(offset.toLong())
            WeekLog(monday,(0L..6L).map { monday.plusDays(it) }.filterTo(mutableSetOf()) { it<=today && it in dates })
        }
    }
    /**
     * Weeks in a row that reached [goal], now and at best. The running week counts once it is reached and never breaks a run.
     * shortcut: past weeks use today's goal, store a goal per week if changing it should keep old runs.
     */
    fun runs(dates:Set<LocalDate>,goal:Int,today:LocalDate):Pair<Int,Int> {
        fun monday(date:LocalDate)=date.minusDays(date.dayOfWeek.value-1L)
        val met=dates.filter { it<=today }.groupingBy(::monday).eachCount().filterValues { it>=goal }.keys
        fun back(from:LocalDate)=generateSequence(from) { it.minusWeeks(1) }.takeWhile { it in met }.count()
        val week=monday(today)
        return back(if(week in met) week else week.minusWeeks(1)) to (met.maxOfOrNull(::back) ?: 0)
    }
    fun gap(mine:SharedAverage?,other:SharedAverage?):Int? {
        if(mine==null || other==null || mine.metric!=other.metric || mine.date!=other.date ||
            mine.days!=other.days || mine.samples!=mine.days || other.samples!=other.days) return null
        return mine.value-other.value
    }
}
