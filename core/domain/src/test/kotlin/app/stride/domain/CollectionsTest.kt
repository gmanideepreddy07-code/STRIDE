package app.stride.domain
import org.junit.Assert.*
import org.junit.Test

class CollectionsTest {
    @Test fun unavailableRewardsCannotBeEquipped() {
        assertFalse(CollectionsCatalog.canEquip("constellation"))
        assertFalse(CollectionsCatalog.canEquip("unknown"))
        assertTrue(CollectionsCatalog.canEquip("signal"))
    }
    @Test fun staleOrLockedPreferencesFallBackToStarter() {
        listOf(null,"unknown","constellation").forEach { assertEquals("orbit",CollectionsCatalog.restoreFrame(it)) }
        assertEquals("ripple",CollectionsCatalog.restoreFrame("ripple"))
    }
}
