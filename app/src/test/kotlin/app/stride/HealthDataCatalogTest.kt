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
        assertTrue(requested.all { it.startsWith("android.permission.health.READ_") })
        assertEquals(41, healthDataCatalog.size)
        assertEquals(41, healthDataCatalog.map { it.record }.toSet().size)
    }
}
