package app.stride.domain

import java.time.*
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToLong

/** The last full Monday to Sunday. Averages need three recorded days, and [before] values three in the week before too. */
data class WeekRecap(val start:LocalDate,val saved:Int,val sleep:Long?,val sleepBefore:Long?,val steps:Long?,val stepsBefore:Long?) {
    companion object {
        /** Shown from Monday to Wednesday. Null later in the week or when nothing was recorded. */
        fun of(saved:Set<LocalDate>,sleep:List<Pair<LocalDate,Long?>>,steps:List<Pair<LocalDate,Long?>>,today:LocalDate):WeekRecap? {
            if(today.dayOfWeek>DayOfWeek.WEDNESDAY) return null
            val start=today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1)
            fun mean(points:List<Pair<LocalDate,Long?>>,from:LocalDate)=points.filter { it.first>=from && it.first<from.plusWeeks(1) }.mapNotNull { it.second }.takeIf { it.size>=3 }?.average()?.roundToLong()
            val recap=WeekRecap(start,saved.count { it>=start && it<start.plusWeeks(1) },mean(sleep,start),mean(sleep,start.minusWeeks(1)),mean(steps,start),mean(steps,start.minusWeeks(1)))
            return recap.takeIf { it.saved>0 || it.sleep!=null || it.steps!=null }
        }
    }
}
