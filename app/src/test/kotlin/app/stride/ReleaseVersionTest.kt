package app.stride

import app.stride.domain.ReleaseNotes
import org.junit.Assert.*
import org.junit.Test

class ReleaseVersionTest {
    @Test fun everyInstalledVersionHasItsOwnReleaseOverview() {
        val newest=ReleaseNotes.history.first()
        assertEquals(BuildConfig.VERSION_CODE,newest.code)
        assertTrue(BuildConfig.VERSION_NAME.startsWith(newest.version+"-"))
    }
}
