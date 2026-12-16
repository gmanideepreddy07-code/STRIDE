package app.stride.domain

import java.time.LocalDate
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class DayContrast(val date:LocalDate,val amount:Long,val baseline:Long,val days:Int)
data class FriendContrast(val difference:Long,val peers:Int)
data class FriendMean(val value:Int,val peers:Int)

object DailyBrief {
    const val USUAL_DAYS=7
    /** The middle half of the recorded days before [before]. Missing days are skipped and too few days give no range. */
    fun usual(points:List<Pair<LocalDate,Long?>>,before:LocalDate):LongRange? {
        val values=points.filter { it.first<before }.mapNotNull { it.second }.sorted()
        if(values.size<USUAL_DAYS) return null
        return values[values.size/4]..values[values.size*3/4]
    }

    // Never substitute an older day when the requested day is missing.
    fun day(points:List<Pair<LocalDate,Long?>>,date:LocalDate,partial:LocalDate?=null):DayContrast? {
        if(partial!=null && date>=partial) return null
        val values=points.toMap()
        val current=values[date] ?: return null
        val prior=(1L..7L).mapNotNull { values[date.minusDays(it)] }
        if(prior.size<3) return null
        return DayContrast(date,current,prior.average().roundToLong(),prior.size)
    }

    // Each friend has equal weight. Match the entire period across pages.
    fun friends(rows:List<SharedAverage?>):FriendContrast? {
        val mine=rows.firstOrNull() ?: return null
        if(mine.metric=="xp" || mine.days<=0 || mine.samples!=mine.days) return null
        val peers=rows.drop(1).filterNotNull().filter { WeeklyRhythm.gap(mine,it)!=null }
        if(peers.isEmpty()) return null
        return FriendContrast(mine.value.toLong()-peers.map { it.value }.average().roundToLong(),peers.size)
    }

    // Also available when the owner has no result. Rows already share a metric and period.
    fun mean(rows:List<SharedAverage?>):FriendMean? {
        val peers=rows.drop(1).filterNotNull().filter { it.metric!="xp" && it.days>0 && it.samples==it.days }
        return if(peers.isEmpty()) null else FriendMean(peers.map { it.value }.average().roundToInt(),peers.size)
    }
}
