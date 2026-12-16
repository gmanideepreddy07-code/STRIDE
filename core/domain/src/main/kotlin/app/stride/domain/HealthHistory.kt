package app.stride.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class HealthMetric(val title: String, val unit: String) {
    Steps("Steps", "steps"), SleepMinutes("Sleep duration", "minutes")
}

data class HealthDay(val date: LocalDate, val values: Map<HealthMetric, Long?>)

data class HealthHistory(
    val days: List<HealthDay>,
    val allowed: Set<HealthMetric>,
    val readAt: Instant,
    val zone: ZoneId,
) {
    /** No records stays missing; an actual recorded zero stays zero. */
    fun total(metric: HealthMetric): Long? {
        if(metric !in allowed) return null
        val available=days.mapNotNull { it.values[metric] }
        return if(available.isEmpty()) null else available.fold(0L, Math::addExact)
    }
    val today:LocalDate get()=readAt.atZone(zone).toLocalDate()
    fun points(metric:HealthMetric)=days.sortedBy { it.date }.map { it.date to it.values[metric] }
    fun daysWithRecords(metric: HealthMetric)=days.count { it.values[metric]!=null }
}

interface HealthHistorySource {
    suspend fun grantedMetrics(): Set<HealthMetric>
    suspend fun aggregate(metric: HealthMetric, start: Instant, end: Instant): Long?
}

class HealthAccessChanged: SecurityException("Health access changed during import")

/** Rebuilds an immutable snapshot; re-reading never adds the same day's totals twice. */
class HealthHistoryImporter(private val source: HealthHistorySource) {
    suspend fun read(
        dayCount: Int,
        now: Instant,
        zone: ZoneId,
        progress: (completed: Int, total: Int) -> Unit = { _,_ -> },
    ): HealthHistory {
        require(dayCount in 1..30)
        val allowed=source.grantedMetrics().toSet()
        if(allowed.isEmpty()) throw HealthAccessChanged()
        val today=now.atZone(zone).toLocalDate()
        val rows=ArrayList<HealthDay>()
        progress(0,dayCount)
        for(index in 0 until dayCount) {
            val date=today.minusDays((dayCount-index-1).toLong())
            val start=date.atStartOfDay(zone).toInstant()
            val end=minOf(date.plusDays(1).atStartOfDay(zone).toInstant(),now)
            val values=linkedMapOf<HealthMetric,Long?>()
            for(metric in allowed) {
                if(!source.grantedMetrics().containsAll(allowed)) throw HealthAccessChanged()
                val value=if(start<end) source.aggregate(metric,start,end) else null
                require(value==null || value>=0) { "Invalid provider aggregate" }
                values[metric]=value
            }
            rows.add(HealthDay(date,values))
            progress(index+1,dayCount)
        }
        if(!source.grantedMetrics().containsAll(allowed)) throw HealthAccessChanged()
        return HealthHistory(rows.toList(),allowed,now,zone)
    }
}
