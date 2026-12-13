package app.stride.domain

import kotlin.math.roundToInt

object CompareStats {
    fun average(days:List<Long?>):Pair<Int,Int>? {
        val observed=days.filterNotNull()
        if(observed.isEmpty()) return null
        return observed.average().roundToInt() to observed.size
    }
    fun sleepLabel(minutes:Int) = (minutes/60).toString()+"h "+minutes%60+"m"
}
