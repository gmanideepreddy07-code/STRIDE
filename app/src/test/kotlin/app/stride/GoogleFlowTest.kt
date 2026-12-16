package app.stride
import org.junit.Assert.*
import org.junit.Test

class GoogleFlowTest {
    @Test fun knownChallenge() {
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",GoogleFlow.challenge("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"))
    }
    @Test fun expiredAndMalformed() {
        val pending="1|"+GoogleFlow.verifier()
        assertTrue(GoogleFlow.fresh(pending,2))
        assertFalse(GoogleFlow.fresh(pending,600002))
        assertFalse(GoogleFlow.fresh("1|",2))
    }
}
