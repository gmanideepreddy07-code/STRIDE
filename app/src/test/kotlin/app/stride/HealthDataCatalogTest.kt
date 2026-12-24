package app.stride

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class HealthDataCatalogTest {
    @Test fun everyCatalogPermissionIsDeclaredAndReadOnly() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        val declared = Regex("android[.]permission[.]health[.][A-Z0-9_]+").findAll(manifest).map { it.value }.toSet()
        val requested = healthDataCatalog.map { it.permission }.toSet()
        assertEquals(requested, declared)
        val allowed = setOf(
            "STEPS",
            "SLEEP",
            "DISTANCE",
            "EXERCISE",
            "FLOORS_CLIMBED",
            "VO2_MAX",
            "HEART_RATE",
            "RESTING_HEART_RATE",
            "HEART_RATE_VARIABILITY",
            "OXYGEN_SATURATION",
            "RESPIRATORY_RATE"
        )
        assertEquals(allowed, requested.map { it.substringAfter("READ_") }.toSet())
        assertEquals(setOf(ACTIVITY, SLEEP, MEASURES), cloudStats.map { it.scope }.toSet())
        val measurements = cloudStats.filter { it.scope == MEASURES }.flatMap { it.codes }
        assertEquals(setOf("pulse", "hrv", "oxygen", "resp", "bpm"), measurements.toSet())
        assertTrue(requested.all { it.startsWith("android.permission.health.READ_") })
        assertEquals(11, healthDataCatalog.size)
        assertEquals(11, healthDataCatalog.map { it.record }.toSet().size)
    }
}
