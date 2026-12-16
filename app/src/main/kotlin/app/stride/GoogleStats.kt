package app.stride

import org.json.JSONObject
import java.time.*
import kotlin.math.roundToLong

internal const val ACTIVITY="activity_and_fitness.readonly"
internal const val SLEEP="sleep.readonly"
internal const val MEASURES="health_metrics_and_measurements.readonly"
internal enum class CloudKind { Daily,Rollup,Session }

/** One Google Health data type. [read] gives numbers in the unit [label] expects, one per entry in [codes]. */
internal class CloudStat(val path:String,val scope:String,val kind:CloudKind,val codes:List<String>,val maxDays:Int=90,val read:(JSONObject)->List<Double?>) {
    val key=path.split("-").let { it.first()+it.drop(1).joinToString("") { part -> part.replaceFirstChar(Char::uppercase) } }
    val field=path.replace('-','_')
}
private fun one(path:String,scope:String,kind:CloudKind,code:String,maxDays:Int=90,read:(JSONObject)->Double?)=CloudStat(path,scope,kind,listOf(code),maxDays) { listOf(read(it)) }
private fun JSONObject.num(key:String)=if(isNull(key)) null else getDouble(key)
private fun JSONObject.minutes(key:String)=if(isNull(key)) null else getString(key).removeSuffix("s").toDouble()/60
private fun JSONObject.rows(key:String)=optJSONArray(key)?.let { list -> List(list.length()) { list.getJSONObject(it) } }.orEmpty()
private fun List<Double?>.total()=filterNotNull().takeIf { it.isNotEmpty() }?.sum()

internal val cloudStats=listOf(
    one("daily-resting-heart-rate",MEASURES,CloudKind.Daily,"pulse") { it.num("beatsPerMinute") },
    one("daily-heart-rate-variability",MEASURES,CloudKind.Daily,"hrv") { it.num("averageHeartRateVariabilityMilliseconds") },
    one("daily-oxygen-saturation",MEASURES,CloudKind.Daily,"oxygen") { it.num("averagePercentage") },
    one("daily-respiratory-rate",MEASURES,CloudKind.Daily,"resp") { it.num("breathsPerMinute") },
    one("daily-sleep-temperature-derivations",MEASURES,CloudKind.Daily,"skin") { it.num("nightlyTemperatureCelsius")?.times(10) },
    one("daily-vo2-max",ACTIVITY,CloudKind.Daily,"vo2") { it.num("vo2Max") },
    one("heart-rate",MEASURES,CloudKind.Rollup,"bpm",14) { it.num("beatsPerMinuteAvg") },
    one("weight",MEASURES,CloudKind.Rollup,"weight") { it.num("weightGramsAvg") },
    one("body-fat",MEASURES,CloudKind.Rollup,"fat") { it.num("bodyFatPercentageAvg")?.times(10) },
    one("core-body-temperature",MEASURES,CloudKind.Rollup,"temp") { it.num("temperatureCelsiusAvg")?.times(10) },
    one("blood-glucose",MEASURES,CloudKind.Rollup,"glucose") { it.num("bloodGlucoseMilligramsPerDeciliterAvg") },
    one("distance",ACTIVITY,CloudKind.Rollup,"distance") { it.num("millimetersSum")?.div(1000) },
    one("floors",ACTIVITY,CloudKind.Rollup,"floors") { it.num("countSum") },
    one("altitude",ACTIVITY,CloudKind.Rollup,"climb") { it.num("gainMillimetersSum")?.div(1000) },
    one("total-calories",ACTIVITY,CloudKind.Rollup,"calories",14) { it.num("kcalSum") },
    one("active-energy-burned",ACTIVITY,CloudKind.Rollup,"burned") { it.num("kcalSum") },
    one("active-zone-minutes",ACTIVITY,CloudKind.Rollup,"azm") { v -> listOf("sumInFatBurnHeartZone","sumInCardioHeartZone","sumInPeakHeartZone").map { v.num(it) }.total() },
    one("active-minutes",ACTIVITY,CloudKind.Rollup,"moving",14) { v ->
        v.rows("activeMinutesRollupByActivityLevel").filter { it.optString("activityLevel") in listOf("MODERATE","VIGOROUS") }.map { it.num("activeMinutesSum") }.total()
    },
    one("sedentary-period",ACTIVITY,CloudKind.Rollup,"sitting") { it.minutes("durationSum") },
    one("run-vo2-max",ACTIVITY,CloudKind.Rollup,"runvo2") { it.num("rateAvg") },
    one("swim-lengths-data",ACTIVITY,CloudKind.Rollup,"swim") { it.num("strokeCountSum") },
    one("exercise",ACTIVITY,CloudKind.Session,"exercise") { v ->
        v.minutes("activeDuration") ?: v.getJSONObject("interval").let { Duration.between(Instant.parse(it.getString("startTime")),Instant.parse(it.getString("endTime"))).seconds/60.0 }
    },
    CloudStat("sleep",SLEEP,CloudKind.Session,listOf("deep","light","rem","awake")) { v ->
        val found=v.optJSONObject("summary")?.rows("stagesSummary").orEmpty()
        listOf("DEEP","LIGHT","REM","AWAKE").map { type -> found.filter { it.optString("type")==type }.map { it.num("minutes") }.total() }
    },
)

/** Stats only Health shows. They are not in [metrics], so they are never offered for sharing. */
private val privateNames=mapOf("skin" to "Skin temperature at night","weight" to "Weight","fat" to "Body fat","temp" to "Body temperature","glucose" to "Blood glucose",
    "climb" to "Elevation gained","calories" to "Calories burned","burned" to "Active calories","azm" to "Active zone minutes","moving" to "Moderate and vigorous minutes",
    "sitting" to "Sedentary time","runvo2" to "Running VO₂ max","swim" to "Swim strokes")
internal fun statName(code:String)=privateNames[code] ?: nameFor(metrics.indexOfFirst { it.first==code })
internal val cloudSections=listOf(
    "Heart and breathing" to listOf("pulse","hrv","oxygen","resp","bpm"),
    "Fitness" to listOf("vo2","runvo2","exercise","azm","moving"),
    "Movement and energy" to listOf("distance","floors","climb","calories","burned","sitting","swim"),
    "Sleep" to listOf("deep","light","rem","awake","skin"),
    "Body" to listOf("weight","fat","temp","glucose"))

internal fun JSONObject.day():LocalDate=getJSONObject("date").let { LocalDate.of(it.getInt("year"),it.getInt("month"),it.getInt("day")) }
/** The local date a session started or ended on. [side] is "start" or "end". */
internal fun JSONObject.sessionDay(side:String,zone:ZoneId):LocalDate =
    optJSONObject("civil"+side.replaceFirstChar(Char::uppercase)+"Time")?.day() ?: Instant.parse(getString(side+"Time"))
        .atZone(optString(side+"UtcOffset").removeSuffix("s").toIntOrNull()?.let { ZoneOffset.ofTotalSeconds(it) } ?: zone).toLocalDate()

/** Adds one page to [into], keyed by stat code. Sessions on one day are added up; a field Google left out stays missing. */
internal fun parseCloudStat(stat:CloudStat,page:JSONObject,zone:ZoneId,into:MutableMap<String,MutableMap<LocalDate,Double>>) {
    val items=page.optJSONArray(if(stat.kind==CloudKind.Rollup) "rollupDataPoints" else "dataPoints") ?: return
    for(i in 0 until items.length()) {
        val row=items.getJSONObject(i)
        val value=row.optJSONObject(stat.key) ?: continue
        val day=when(stat.kind) {
            CloudKind.Daily -> value.day()
            CloudKind.Rollup -> row.getJSONObject("civilStartTime").day()
            CloudKind.Session -> value.getJSONObject("interval").sessionDay(if(stat.path=="sleep") "end" else "start",zone)
        }
        stat.codes.zip(stat.read(value)).forEach { (code,n) ->
            if(n!=null) {
                require(n>=0)
                val days=into.getOrPut(code) { mutableMapOf() }
                days[day]=if(stat.kind==CloudKind.Session) (days[day] ?: 0.0)+n else n
            }
        }
    }
}
internal fun Map<LocalDate,Double>.whole()=mapValues { it.value.roundToLong() }
