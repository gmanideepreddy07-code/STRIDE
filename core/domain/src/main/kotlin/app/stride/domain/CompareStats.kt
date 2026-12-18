package app.stride.domain

import kotlin.math.roundToInt

object CompareStats {
    fun average(days:List<Long?>):Pair<Int,Int>? {
        val observed=days.filterNotNull()
        if(observed.isEmpty()) return null
        return observed.average().roundToInt() to observed.size
    }
    /** The average of the recorded days in the [span] days ending on [end]. Null when none were recorded. */
    fun period(metric:String,days:Map<java.time.LocalDate,Long>,span:Int,end:java.time.LocalDate):SharedAverage? =
        average(List(span) { days[end.minusDays(it.toLong())] })?.let { (value,n) -> SharedAverage(metric,span,end.toString(),value,n) }
    fun sleepLabel(minutes:Int) = (minutes/60).toString()+"h "+minutes%60+"m"
}
