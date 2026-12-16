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
    fun gap(mine:SharedAverage?,other:SharedAverage?):Int? {
        if(mine==null || other==null || mine.metric!=other.metric || mine.date!=other.date ||
            mine.days!=other.days || mine.samples!=mine.days || other.samples!=other.days) return null
        return mine.value-other.value
    }
    fun page(count:Int,offset:Int):IntRange {
        require(count>0 && offset in 0..(count-1)/7)
        val end=count-offset*7
        return maxOf(0,end-7) until end
    }
}
