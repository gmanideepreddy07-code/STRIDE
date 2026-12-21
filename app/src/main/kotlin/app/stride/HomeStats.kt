package app.stride

import app.stride.domain.*
import java.time.LocalDate

internal fun statDays(history:HealthHistory?,more:Map<String,Map<LocalDate,Long>>)=more+listOf("sleep" to HealthMetric.SleepMinutes,"steps" to HealthMetric.Steps)
    .filter { history!=null && it.second in history.allowed }
    .associate { (code,metric) -> code to requireNotNull(history).points(metric).mapNotNull { (day,v) -> v?.let { day to it } }.toMap() }
