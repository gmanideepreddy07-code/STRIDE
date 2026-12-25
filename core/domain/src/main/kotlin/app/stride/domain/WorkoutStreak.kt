package app.stride.domain

import java.time.*

fun workoutDate(start:Instant,recordedOffset:ZoneOffset?,deviceZone:ZoneId):LocalDate =
    start.atZone(recordedOffset ?: deviceZone).toLocalDate()

enum class WorkoutDay { Active, Rest, NoData, Future }

/** Recalculate from the latest daily evidence. A later sync may bridge a previous break. */
class WorkoutStreak(val today:LocalDate,workouts:Set<LocalDate>,markedRest:Set<LocalDate>) {
    val monday:LocalDate=today.minusDays(today.dayOfWeek.value-1L)
    private val active=workouts.filterTo(mutableSetOf()) { it<=today }
    val rests=markedRest.filterTo(mutableSetOf()) { it<today && it !in active }.toSet()
    val restsThisWeek=rests.count { it>=monday }

    // A third or later confirmed rest in a Monday–Sunday week starts a new run.
    private val lastBreak=rests.groupBy { it.minusDays(it.dayOfWeek.value-1L) }
        .values.filter { it.size>2 }.maxOfOrNull { it.max() }
    private val run=active.filter { lastBreak==null || it>lastBreak }
    val count=run.size
    val gaps=run.minOrNull()?.let { first ->
        val completed=today.toEpochDay()-first.toEpochDay()
        (completed-run.count { it<today }-rests.count { it>=first }).toInt()
    } ?: 0

    fun status(date:LocalDate)=when {
        date>today -> WorkoutDay.Future
        date in active -> WorkoutDay.Active
        date in rests -> WorkoutDay.Rest
        else -> WorkoutDay.NoData
    }
}

/** Only dates are persisted. A missing source result never erases earlier workout evidence. */
data class WorkoutLog(
    val active:Set<LocalDate> = emptySet(),
    val rests:Set<LocalDate> = emptySet(),
    val resetThrough:LocalDate?=null
) {
    fun include(dates:Set<LocalDate>,today:LocalDate):WorkoutLog {
        val synced=dates.filter { it<=today && (resetThrough==null || it>resetThrough) }
        return copy(active=active+synced,rests=rests-synced.toSet())
    }

    fun toggleRest(date:LocalDate,today:LocalDate):WorkoutLog {
        if(date>=today || date in active || (resetThrough!=null && date<=resetThrough)) return this
        return copy(rests=if(date in rests) rests-date else rests+date)
    }

    fun encode()=listOf(resetThrough?.toEpochDay()?.toString().orEmpty(),
        active.joinToString(",") { it.toEpochDay().toString() },
        rests.joinToString(",") { it.toEpochDay().toString() }).joinToString("|")

    companion object {
        fun decode(value:String):WorkoutLog {
            fun dates(text:String)=if(text.isEmpty()) emptySet() else text.split(',').mapTo(mutableSetOf()) { LocalDate.ofEpochDay(it.toLong()) }
            val parts=value.split('|')
            require(parts.size==3)
            return WorkoutLog(dates(parts[1]),dates(parts[2]),parts[0].takeIf { it.isNotEmpty() }?.let { LocalDate.ofEpochDay(it.toLong()) })
        }
    }
}
