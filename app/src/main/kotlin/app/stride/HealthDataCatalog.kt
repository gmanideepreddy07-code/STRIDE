package app.stride

import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.*
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import app.stride.domain.HealthRecordCount
import app.stride.domain.HealthRecordPage
import app.stride.domain.countHealthRecords
import java.time.Instant
import kotlin.reflect.KClass

data class HealthDataType(val title: String, val group: String, val record: KClass<out Record>, val feature: Int? = null) {
    val permission: String get() = HealthPermission.getReadPermission(record)
    fun supported(client: HealthConnectClient): Boolean = feature == null ||
        client.features.getFeatureStatus(feature) == HealthConnectFeatures.FEATURE_STATUS_AVAILABLE
}

val healthDataCatalog = listOf(
    HealthDataType("Steps", "Activity", StepsRecord::class),
    HealthDataType("Distance", "Activity", DistanceRecord::class),
    HealthDataType("Floors climbed", "Activity", FloorsClimbedRecord::class),
    HealthDataType("Exercise sessions", "Activity", ExerciseSessionRecord::class),
    HealthDataType("VO₂ max", "Activity", Vo2MaxRecord::class),
    HealthDataType("Sleep sessions and stages", "Sleep & wellness", SleepSessionRecord::class),
    HealthDataType("Heart rate", "Vitals", HeartRateRecord::class),
    HealthDataType("Resting heart rate", "Vitals", RestingHeartRateRecord::class),
    HealthDataType("Heart rate variability", "Vitals", HeartRateVariabilityRmssdRecord::class),
    HealthDataType("Oxygen saturation", "Vitals", OxygenSaturationRecord::class),
    HealthDataType("Respiratory rate", "Vitals", RespiratoryRateRecord::class),
)

data class HealthTypeOverview(val title: String, val group: String, val records: HealthRecordCount)

suspend fun readHealthOverview(
    client: HealthConnectClient,
    start: Instant,
    end: Instant,
    progress: (Int, Int) -> Unit,
): List<HealthTypeOverview> {
    val granted = client.permissionController.getGrantedPermissions()
    val types = healthDataCatalog.filter { it.supported(client) && it.permission in granted }
    check(types.isNotEmpty())
    val required = types.map { it.permission }.toSet()
    suspend fun checkAccess() {
        if (!client.permissionController.getGrantedPermissions().containsAll(required)) throw SecurityException()
    }
    val result = types.mapIndexed { index, type ->
        val count = countHealthRecords(checkAccess = { checkAccess() }, readPage = { token ->
            val page = client.readRecords(ReadRecordsRequest(
                recordType = type.record,
                timeRangeFilter = TimeRangeFilter.between(start, end),
                pageSize = 500,
                pageToken = token,
            ))
            HealthRecordPage(page.records.size, page.pageToken)
        })
        progress(index + 1, types.size)
        HealthTypeOverview(type.title, type.group, count)
    }
    checkAccess()
    return result
}
