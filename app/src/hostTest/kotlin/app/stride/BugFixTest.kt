package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.design.*
import app.stride.domain.*
import java.time.LocalDate
import org.junit.*
import org.junit.Assert.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=android.app.Application::class)
class BugFixTest {
    @get:Rule val ui=createComposeRule()
    private val day=LocalDate.of(2026,12,13)
    private fun show(content:@Composable ()->Unit)=ui.setContent {
        StrideDesign(StrideTheme.Light) { CompositionLocalProvider(LocalReducedMotion provides true,LocalInspectionMode provides true) { Column(Modifier.verticalScroll(rememberScrollState())) { content() } } }
    }
    private fun challenges(value:Long?,vararg items:EveryoneChallenge)=show { ChallengesContent("me",mapOf("me" to "You","a" to "Maya","b" to "Alex"),items.toList(),emptyList(),{ value },day,false) }
    private fun steps(id:String,target:Int,on:LocalDate=day,done:List<String> = emptyList())=EveryoneChallenge(id,"a",ChallengeKind.Steps,target,on,done)

    @Test fun accountDeletionRequiresConfirmationForTheCurrentUser() {
        val deleted = mutableListOf<String>()
        var user by mutableStateOf("first")
        var busy by mutableStateOf(false)
        show { DeleteAccountButton(user, busy) { deleted.add(it) } }
        val open = ui.onNodeWithText("Delete account")
        val confirm = ui.onNodeWithText("Delete permanently")
        open.performClick()
        ui.onNodeWithText("Cancel").performClick()
        confirm.assertDoesNotExist()
        open.performClick()
        ui.runOnIdle { user = "second" }
        confirm.assertDoesNotExist()
        open.performClick()
        ui.runOnIdle { busy = true }
        confirm.assertIsNotEnabled()
        ui.runOnIdle {
            assertEquals(emptyList<String>(), deleted)
            busy = false
        }
        confirm.performClick()
        confirm.assertDoesNotExist()
        ui.runOnIdle { assertEquals(listOf("second"), deleted) }
    }

    @Test fun aSecondTargetNeverPromisesXpAgain() {
        challenges(9000,steps("1",5000,done=listOf("me")),steps("2",8000))
        ui.onNodeWithText("Claim 50 XP").assertDoesNotExist()
        ui.onNodeWithText("Mark as finished").assertExists()
        ui.onNodeWithText("From Maya, XP already earned").assertExists()
    }
    @Test fun aFirstTargetStillPays() {
        challenges(9000,steps("1",5000))
        ui.onNodeWithText("Claim 50 XP").assertExists()
    }
    @Test fun tomorrowsStepsDoNotMentionSleep() {
        challenges(null,steps("1",5000,day.plusDays(1)))
        ui.onNodeWithText("Counts tomorrow.").assertExists()
        ui.onNodeWithText("Check back when you wake up.").assertDoesNotExist()
    }
    @Test fun tonightsSleepStillDoes() {
        challenges(null,EveryoneChallenge("1","a",ChallengeKind.Sleep,450,day.plusDays(1),emptyList()))
        ui.onNodeWithText("Check back when you wake up.").assertExists()
    }
    @Test fun connectedWithoutReadingsIsNotToldToConnect() {
        show { CircleBoard(day,Lanes(listOf("You"),emptyList()),mapOf("sleep" to emptyMap(),"steps" to emptyMap()),Glance.Ready,{},{ _,_ -> },{}) }
        ui.onNodeWithText("Connect your health data").assertDoesNotExist()
        ui.onNodeWithText("No readings for these days yet.").assertExists()
        ui.onNodeWithText("Check your health data").assertExists()
    }
    @Test fun homeSwitchesBetweenFriendsAndToday() {
        val selected=androidx.compose.runtime.mutableStateOf(Destination.Home)
        show {
            TodayContent(day,PersonalXp(),Lanes(listOf("You"),emptyList()),null,Glance.NoAccess,
                day=selected.value==Destination.Today,section={ selected.value=it })
        }
        ui.onNodeWithText("Save today").assertDoesNotExist()
        ui.onNode(hasText("Today") and hasClickAction()).performClick()
        ui.onNodeWithText("Save today").assertExists()
        ui.onNode(hasText("Friends") and hasClickAction()).performClick()
        ui.onNodeWithText("Save today").assertDoesNotExist()
    }
    @Test fun saveProblemShowsRightUnderTheButton() {
        val note="No steps or sleep recorded yet today."
        show { TodayContent(day,PersonalXp(),Lanes(listOf("You"),emptyList()),null,Glance.NoAccess,note=note,day=true) }
        val button=ui.onNodeWithText("Save today").getUnclippedBoundsInRoot()
        val text=ui.onNodeWithText(note).getUnclippedBoundsInRoot()
        val next=ui.onNodeWithText("Goal, badges and level").getUnclippedBoundsInRoot()
        assert(text.top>=button.bottom && text.bottom<=next.top) { "$button $text $next" }
    }
    @Test fun statsAreReadAgainAfterLeavingTheApp() {
        val owner=object:LifecycleOwner { override val lifecycle=LifecycleRegistry(this) }
        var reads=0
        ui.runOnUiThread { owner.lifecycle.currentState=Lifecycle.State.RESUMED }
        ui.setContent { CompositionLocalProvider(LocalLifecycleOwner provides owner) { LoadStatsOnReturn { reads++ } } }
        ui.runOnIdle { assertEquals(1,reads);owner.lifecycle.currentState=Lifecycle.State.CREATED }
        ui.runOnIdle { owner.lifecycle.currentState=Lifecycle.State.RESUMED }
        ui.runOnIdle { assertEquals(2,reads) }
    }
}
