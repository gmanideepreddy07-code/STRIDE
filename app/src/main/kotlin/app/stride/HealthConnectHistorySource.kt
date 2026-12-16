package app.stride

import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import app.stride.domain.HealthHistorySource
import app.stride.domain.HealthMetric
import java.time.Instant

/** Reads aggregates only. No raw records, logs, network uploads or demo-store writes. */
class HealthConnectHistorySource(private val client: HealthConnectClient): HealthHistorySource {
    override suspend fun grantedMetrics(): Set<HealthMetric> {
        val permissions=client.permissionController.getGrantedPermissions()
        return buildSet {
            if(HealthPermission.getReadPermission(StepsRecord::class) in permissions) add(HealthMetric.Steps)
            if(HealthPermission.getReadPermission(SleepSessionRecord::class) in permissions) add(HealthMetric.SleepMinutes)
        }
    }
    override suspend fun aggregate(metric: HealthMetric,start: Instant,end: Instant): Long? {
        val filter=TimeRangeFilter.between(start,end)
        return when(metric) {
            HealthMetric.Steps -> client.aggregate(AggregateRequest(setOf(StepsRecord.COUNT_TOTAL),filter))[StepsRecord.COUNT_TOTAL]
            HealthMetric.SleepMinutes -> {
                val nights=client.nightsEnding(start,end)
                if(nights.isEmpty()) null else client.aggregate(AggregateRequest(setOf(SleepSessionRecord.SLEEP_DURATION_TOTAL),
                    TimeRangeFilter.between(nights.minOf { it.startTime },nights.maxOf { it.endTime })))[SleepSessionRecord.SLEEP_DURATION_TOTAL]?.toMinutes()
            }
        }
    }
}
