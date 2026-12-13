package app.stride.domain

data class WeekSummary(val count:Int,val average:Double?)

fun HealthHistory.completedWeeks(metric:HealthMetric):Pair<WeekSummary,WeekSummary> {
    val today=readAt.atZone(zone).toLocalDate()
    val records=days.associateBy { it.date }
    fun week(offset:Int):WeekSummary {
        val values=(1..7).mapNotNull { day ->
            if(metric in allowed) records[today.minusDays((day+offset).toLong())]?.values?.get(metric) else null
        }
        return WeekSummary(values.size,if(values.size>=4) values.average() else null)
    }
    return week(0) to week(7)
}
