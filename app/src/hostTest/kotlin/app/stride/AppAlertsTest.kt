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
class AppAlertsTest {
    private val ctx:Context get()=RuntimeEnvironment.getApplication()
    private val manager get()=ctx.getSystemService(NotificationManager::class.java)
    private val jobs get()=ctx.getSystemService(JobScheduler::class.java)
    private val next=BuildConfig.VERSION_CODE+1
    @Before fun allow() { Shadows.shadowOf(ctx as Application).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS) }
    private fun page(tag:String):String? {
        val notice=manager.activeNotifications.single { it.tag==tag }
        val page=Shadows.shadowOf(notice.notification.contentIntent).savedIntent.getStringExtra("open")
        assertTrue(page in ChallengeAlerts.routes)
        return page
    }
    @Test fun onlyNewerUnseenReleases() {
        AppAlerts.set(ctx,AppAlerts.UPDATE,true)
        AppAlerts.update(ctx,next-1,"current")
        assertTrue(manager.activeNotifications.isEmpty())
        AppAlerts.update(ctx,next,"new")
        assertEquals("profile",page(AppAlerts.UPDATE))
        manager.cancelAll()
        AppAlerts.update(ctx,next,"new")
        assertTrue(manager.activeNotifications.isEmpty())
        AppAlerts.reviewed(ctx,next+1)
        AppAlerts.update(ctx,next+1,"reviewed")
        assertTrue(manager.activeNotifications.isEmpty())
        AppAlerts.update(ctx,next+2,"newer")
        assertEquals(1,manager.activeNotifications.size)
    }
    @Test fun oneReminderUntilReconnected() {
        AppAlerts.set(ctx,AppAlerts.CONNECTION,true)
        AppAlerts.connection(ctx,true)
        assertTrue(manager.activeNotifications.isEmpty())
        AppAlerts.connection(ctx,false)
        assertEquals("health/data",page(AppAlerts.CONNECTION))
        manager.cancelAll()
        AppAlerts.connection(ctx,false)
        assertTrue(manager.activeNotifications.isEmpty())
        AppAlerts.connection(ctx,true)
        AppAlerts.connection(ctx,false)
        assertEquals(1,manager.activeNotifications.size)
        AppAlerts.connection(ctx,true)
        assertTrue(manager.activeNotifications.isEmpty())
    }
    @Test fun googleConnectionClearsReminderEvenWithoutReadings() {
        AppAlerts.set(ctx,AppAlerts.CONNECTION,true)
        AppAlerts.connection(ctx,false)
        assertEquals(1,manager.activeNotifications.size)
        GoogleHealth.connect(ctx,setOf(GoogleHealth.scopes.first()))
        kotlinx.coroutines.runBlocking { AppAlerts.check(ctx) }
        assertTrue(manager.activeNotifications.isEmpty())
    }
    @Test fun deniedPermissionDoesNotConsumeTheReminder() {
        AppAlerts.set(ctx,AppAlerts.CONNECTION,true)
        Shadows.shadowOf(ctx as Application).denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        AppAlerts.connection(ctx,false)
        assertTrue(manager.activeNotifications.isEmpty())
        allow()
        AppAlerts.connection(ctx,false)
        assertEquals(1,manager.activeNotifications.size)
    }
    @Test fun independentOptInsAndDestinations() {
        AppAlerts.update(ctx,next,"new")
        AppAlerts.connection(ctx,false)
        assertTrue(manager.activeNotifications.isEmpty())
        AppAlerts.set(ctx,AppAlerts.UPDATE,true)
        AppAlerts.set(ctx,AppAlerts.CONNECTION,true)
        AppAlerts.update(ctx,next,"new")
        AppAlerts.connection(ctx,false)
        assertEquals("profile",page(AppAlerts.UPDATE))
        assertEquals("health/data",page(AppAlerts.CONNECTION))
        AppAlerts.set(ctx,AppAlerts.UPDATE,false)
        assertEquals(AppAlerts.CONNECTION,manager.activeNotifications.single().tag)
        assertNotNull(jobs.getPendingJob(AppAlerts.JOB))
        AppAlerts.set(ctx,AppAlerts.CONNECTION,false)
        assertNull(jobs.getPendingJob(AppAlerts.JOB))
        assertTrue(manager.activeNotifications.isEmpty())
    }
}
