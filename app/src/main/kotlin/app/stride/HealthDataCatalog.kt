@file:OptIn(androidx.health.connect.client.feature.ExperimentalMindfulnessSessionApi::class)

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

/** Every health/fitness Record in the pinned stable SDK. Medical resources are a separate API. */
val healthDataCatalog = listOf(
    HealthDataType("Steps", "Activity", StepsRecord::class),
    HealthDataType("Step cadence", "Activity", StepsCadenceRecord::class),
    HealthDataType("Distance", "Activity", DistanceRecord::class),
    HealthDataType("Elevation gained", "Activity", ElevationGainedRecord::class),
    HealthDataType("Floors climbed", "Activity", FloorsClimbedRecord::class),
    HealthDataType("Exercise sessions", "Activity", ExerciseSessionRecord::class),
    HealthDataType("Cycling cadence", "Activity", CyclingPedalingCadenceRecord::class),
    HealthDataType("Planned exercise", "Activity", PlannedExerciseSessionRecord::class, HealthConnectFeatures.FEATURE_PLANNED_EXERCISE),
    HealthDataType("Speed", "Activity", SpeedRecord::class),
    HealthDataType("Power", "Activity", PowerRecord::class),
    HealthDataType("Wheelchair pushes", "Activity", WheelchairPushesRecord::class),
    HealthDataType("Active energy", "Activity", ActiveCaloriesBurnedRecord::class),
    HealthDataType("Total energy", "Activity", TotalCaloriesBurnedRecord::class),
    HealthDataType("VO₂ max", "Activity", Vo2MaxRecord::class),
    HealthDataType("Sleep sessions and stages", "Sleep & wellness", SleepSessionRecord::class),
    HealthDataType("Mindfulness sessions", "Sleep & wellness", MindfulnessSessionRecord::class, HealthConnectFeatures.FEATURE_MINDFULNESS_SESSION),
    HealthDataType("Heart rate", "Vitals", HeartRateRecord::class),
    HealthDataType("Resting heart rate", "Vitals", RestingHeartRateRecord::class),
    HealthDataType("Heart rate variability", "Vitals", HeartRateVariabilityRmssdRecord::class),
    HealthDataType("Blood pressure", "Vitals", BloodPressureRecord::class),
    HealthDataType("Blood glucose", "Vitals", BloodGlucoseRecord::class),
    HealthDataType("Oxygen saturation", "Vitals", OxygenSaturationRecord::class),
    HealthDataType("Respiratory rate", "Vitals", RespiratoryRateRecord::class),
    HealthDataType("Body temperature", "Vitals", BodyTemperatureRecord::class),
    HealthDataType("Skin temperature", "Vitals", SkinTemperatureRecord::class, HealthConnectFeatures.FEATURE_SKIN_TEMPERATURE),
    HealthDataType("Height", "Body measurements", HeightRecord::class),
    HealthDataType("Weight", "Body measurements", WeightRecord::class),
    HealthDataType("Body fat", "Body measurements", BodyFatRecord::class),
    HealthDataType("Body water mass", "Body measurements", BodyWaterMassRecord::class),
    HealthDataType("Bone mass", "Body measurements", BoneMassRecord::class),
    HealthDataType("Lean body mass", "Body measurements", LeanBodyMassRecord::class),
    HealthDataType("Basal metabolic rate", "Body measurements", BasalMetabolicRateRecord::class),
    HealthDataType("Hydration", "Nutrition", HydrationRecord::class),
    HealthDataType("Nutrition", "Nutrition", NutritionRecord::class),
    HealthDataType("Basal body temperature", "Cycle & reproductive health", BasalBodyTemperatureRecord::class),
    HealthDataType("Cervical mucus", "Cycle & reproductive health", CervicalMucusRecord::class),
    HealthDataType("Intermenstrual bleeding", "Cycle & reproductive health", IntermenstrualBleedingRecord::class),
    HealthDataType("Menstruation flow", "Cycle & reproductive health", MenstruationFlowRecord::class),
    HealthDataType("Menstruation periods", "Cycle & reproductive health", MenstruationPeriodRecord::class),
    HealthDataType("Ovulation tests", "Cycle & reproductive health", OvulationTestRecord::class),
    HealthDataType("Sexual activity", "Cycle & reproductive health", SexualActivityRecord::class),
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
