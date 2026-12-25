package app.stride

import android.app.*
import android.app.job.JobScheduler
import android.content.Context
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=Application::class)
class ChallengeAlertsTest {
    private val ctx:Context get()=RuntimeEnvironment.getApplication()
    private val manager get()=ctx.getSystemService(NotificationManager::class.java)
    private val first=Invite("Maya challenged everyone: 5 km","Today, for 50 XP","challenges","a")
    private val second=Invite("Alex wants to be friends","Accept or decline","requests","b")
    @Before fun allow() { Shadows.shadowOf(ctx as Application).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS) }
    @Test fun eachItemIsAnnouncedOnceAndOpensItsPage() {
        ChallengeAlerts.set(ctx,true)
        ChallengeAlerts.announce(ctx,listOf(first))
        assertEquals("challenges",Shadows.shadowOf(manager.activeNotifications.single().notification.contentIntent).savedIntent.getStringExtra("open"))
        assertEquals(Notification.VISIBILITY_PRIVATE,manager.activeNotifications.single().notification.visibility)
        manager.cancelAll()
        ChallengeAlerts.announce(ctx,listOf(first,second))
        assertEquals(listOf("b"),manager.activeNotifications.map { it.tag })
    }
    @Test fun whatTheAppShowedIsNotAnnounced() {
        ChallengeAlerts.set(ctx,true)
        ChallengeAlerts.announce(ctx,listOf(first))
        ChallengeAlerts.seen(ctx,listOf(first,second))
        ChallengeAlerts.announce(ctx,listOf(first,second))
        assertEquals(0,manager.activeNotifications.size)
    }
    @Test fun anAppBehindTheCheckDoesNotCauseARepeat() {
        ChallengeAlerts.set(ctx,true)
        ChallengeAlerts.announce(ctx,listOf(first,second))
        manager.cancelAll()
        ChallengeAlerts.seen(ctx,listOf(first))
        ChallengeAlerts.announce(ctx,listOf(first,second))
        assertEquals(0,manager.activeNotifications.size)
    }
    @Test fun offMeansNoCheckAndNoNotification() {
        val jobs=ctx.getSystemService(JobScheduler::class.java)
        ChallengeAlerts.set(ctx,true)
        assertEquals(1,jobs.allPendingJobs.size)
        ChallengeAlerts.set(ctx,false)
        assertEquals(0,jobs.allPendingJobs.size)
        ChallengeAlerts.announce(ctx,listOf(first))
        assertEquals(0,manager.activeNotifications.size)
    }
    @Test fun signOutCancelsJobAndClearsNotifications() {
        val jobs=ctx.getSystemService(JobScheduler::class.java)
        ChallengeAlerts.set(ctx,true)
        ChallengeAlerts.announce(ctx,listOf(first))
        assertEquals(1,jobs.allPendingJobs.size)
        assertEquals(1,manager.activeNotifications.size)
        ChallengeAlerts.clearOnSignOut(ctx)
        assertFalse(ChallengeAlerts.on(ctx))
        assertEquals(0,jobs.allPendingJobs.size)
        assertEquals(0,manager.activeNotifications.size)
    }
}
