package app.stride.domain

import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

enum class Outcome { Won,Drawn,Lost }
data class Round(val metric:String,val mine:Int,val theirs:Int)
data class FaceoffResult(val date:LocalDate,val rounds:List<Round>) {
    val mine get()=rounds.sumOf { it.mine }
    val theirs get()=rounds.sumOf { it.theirs }
    val outcome get()=if(mine>theirs) Outcome.Won else if(mine<theirs) Outcome.Lost else Outcome.Drawn
}

/** One day against a friend. Each person is measured against their own 30-day average, never against the other's numbers. */
object Faceoff {
    val metrics=listOf("steps","sleep")
    /** 50 to 100. A quiet day keeps half, and steps beyond the usual add nothing. Null without a full day and a week of history. */
    fun points(rows:List<SharedAverage>,metric:String,date:LocalDate):Int? {
        fun row(days:Int)=rows.firstOrNull { it.metric==metric && it.days==days && it.date==date.toString() }
        val day=row(1) ?: return null
        val usual=row(30)?.takeIf { it.samples>=DailyBrief.USUAL_DAYS && it.value>0 } ?: return null
        val ratio=day.value.toDouble()/usual.value
        return 50+(50*(if(metric=="sleep") (1-abs(ratio-1)).coerceAtLeast(0.0) else ratio.coerceAtMost(1.0))).roundToInt()
    }
    fun played(rows:List<SharedAverage>,date:LocalDate)=metrics.any { points(rows,it,date)!=null }
    /** [rows] is one friendship's board, holding both people. Only stats both sent are scored. */
    fun result(rows:List<SharedAverage>,date:LocalDate):FaceoffResult? {
        val (mine,theirs)=rows.partition { it.self }
        val rounds=metrics.mapNotNull { m -> points(mine,m,date)?.let { a -> points(theirs,m,date)?.let { b -> Round(m,a,b) } } }
        return if(rounds.isEmpty()) null else FaceoffResult(date,rounds)
    }
}

/** A guess about one future day's steps: 0 below, 1 within and 2 above your usual range. */
object DayCall {
    /** Ends two days before [date] and starts at a fixed day, so the range is the same when calling and when settling. */
    fun range(points:List<Pair<LocalDate,Long?>>,date:LocalDate)=DailyBrief.usual(points.filter { it.first>=date.minusDays(22) },date.minusDays(1))
    /** Null while [date] is unfinished, or when the day or its range is missing. */
    fun landed(points:List<Pair<LocalDate,Long?>>,date:LocalDate,today:LocalDate):Int? {
        if(date>=today) return null
        val usual=range(points,date) ?: return null
        val value=points.firstOrNull { it.first==date }?.second ?: return null
        return if(value<usual.first) 0 else if(value>usual.last) 2 else 1
    }
}

object Milestones {
    val days=listOf(1,7,14,30,50,100,200,365,500,1000)
    fun earned(saved:Int)=days.filter { it<=saved }
    fun next(saved:Int)=days.firstOrNull { it>saved }
}
