package app.stride.domain

import kotlin.math.roundToLong

object ComparisonMath {
    fun stageMinutes(intervals:List<Pair<Long,Long>>,start:Long,end:Long):Long? {
        var cursor=start
        var total=0L
        for((a,b) in intervals.sortedBy { it.first }) {
            val left=maxOf(a,cursor)
            val right=minOf(b,end)
            if(right>left) { total+=right-left;cursor=right }
        }
        return if(total==0L) null else (total/60000.0).roundToLong()
    }

    // Use elapsed time between adjacent readings. Never fill long gaps.
    fun heart(samples:List<Pair<Long,Long>>,metric:String):Long? {
        var observed=0L
        var total=0L
        samples.sortedBy { it.first }.distinctBy { it.first }.zipWithNext { a,b ->
            val dt=b.first-a.first
            if(dt in 1L..60000L) {
                val zone=listOf(100,120,140,160,180).count { a.second>=it }
                observed+=dt
                total+=dt*when {
                    metric=="load" -> zone
                    metric=="z$zone" -> 1
                    else -> 0
                }
            }
        }
        return if(observed<60000) null else (total/60000.0).roundToLong()
    }
}
