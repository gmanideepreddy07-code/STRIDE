package app.stride
import org.junit.Assert.*
import org.junit.Test
import java.net.URL

class UpdatesTest {
    @Test fun localBuildExplainsWhyNoDownloadIsOffered() {
        assertTrue(ReleaseFeed.status("v0.39.0-42",43).contains("ahead"))
        assertTrue(ReleaseFeed.status("v0.40.0-43",43).contains("installed"))
        assertTrue(ReleaseFeed.status("v0.41.0-44",43).contains("available"))
    }
    @Test fun acceptsStableBuildTagsOnly() {
        assertEquals(36,ReleaseFeed.code("v0.32.1-36"))
        for(bad in listOf("v0.32.1","v1.0.0-0","../v1.0.0-2","v0.1.0-999999999999","v0.32.1-36-beta"))
            assertNull(ReleaseFeed.code(bad))
    }
    @Test fun downloadHostsAndSchedule() {
        assertTrue(ReleaseFeed.allowed(URL("https://release-assets.githubusercontent.com/a")))
        for(bad in listOf("http://github.com","https://github.com.example.com","https://example.com@github.com","https://github.com:9090"))
            assertFalse(ReleaseFeed.allowed(URL(bad)))
        assertTrue(ReleaseFeed.due(0,10))
        assertFalse(ReleaseFeed.due(100,10))
        assertFalse(ReleaseFeed.due(3599999L,0));assertTrue(ReleaseFeed.due(3600000L,0))
    }
}
