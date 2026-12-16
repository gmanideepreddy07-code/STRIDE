package app.stride

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ProfileSetupTest {
    @Test fun existingProfileIsNeverReplaced() = runBlocking {
        assertEquals("original", ProfileSetup.ensure({ "original" }) { _,_ -> error("unexpected insert") })
    }

    @Test fun createsValidAliasAndRetriesCollision() = runBlocking {
        var count=0
        val result=ProfileSetup.ensure<String>({ null }) { id,label ->
            assertTrue(id.matches(Regex("[a-z0-9_]{3,24}")))
            assertTrue(label.length in 1..60)
            if(++count==1) throw OnlineFailure(409)
            label
        }
        assertTrue(result.isNotBlank())
        assertEquals(2,count)
    }

    @Test fun acceptsProfileCreatedOnAnotherDevice() = runBlocking {
        var reads=0
        val result=ProfileSetup.ensure({ if(++reads==1) null else "other" }) { _,_ -> throw OnlineFailure(409) }
        assertEquals("other",result)
    }

    @Test fun neverRetriesDeniedWrites() {
        var count=0
        try {
            runBlocking { ProfileSetup.ensure<String>({null}) { _,_ -> count++;throw OnlineFailure(403) } }
            fail("Expected access error")
        } catch(e:OnlineFailure) { assertEquals(403,e.status) }
        assertEquals(1,count)
    }
}
