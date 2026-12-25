package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import app.stride.design.*
import app.stride.domain.*
import java.time.LocalDate
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=android.app.Application::class)
class RelayPageTest {
    @get:Rule val ui=createComposeRule()
    private val today=LocalDate.of(2026,12,23)
    private val names=mapOf("me" to "You","a" to "Maya","b" to "Alex")
    private val started=mutableListOf<Pair<RelayPlan,Set<String>>>()
    private val answers=mutableListOf<String>()
    private fun relay(creator:String="me",joined:Boolean=true,mine:Set<LocalDate> = emptySet(),done:Boolean=false)=Relay("r",creator,today.minusDays(2),RelayPlan(25,5,5000),false,
        listOf(Runner("me",joined,done,mine),Runner("a",true,false,setOf(today))))
    private fun show(vararg all:Relay,routes:Boolean=false,meters:Map<LocalDate,Long>? = emptyMap())=ui.setContent { StrideDesign(StrideTheme.Light) { CompositionLocalProvider(LocalReducedMotion provides true) {
        Column(Modifier.verticalScroll(rememberScrollState())) { RelayContent("me",names,listOf("a","b"),all.toList(),meters,today,routesAvailable=routes,start={ p,f -> started.add(p to f) },answer={ op,_ -> answers.add(op) }) }
    } } }
    private fun tap(text:String)=ui.onNodeWithText(text).performScrollTo().performClick()
    private fun press(label:String,times:Int)=repeat(times) { ui.onNodeWithContentDescription(label).performScrollTo().performClick() }
    @Test fun unconfirmedRoutesOnlyOfferGoa() {
        show()
        ui.onNodeWithText("Pune").assertDoesNotExist()
        ui.onNodeWithText("Ooty").assertDoesNotExist()
        ui.onNodeWithText("Hyderabad to Goa").assertExists()
        tap("Start and invite 2 friends")
        ui.runOnIdle { assertEquals(RelayRoute.Goa,started.single().first.route) }
    }
    @Test fun starterPicksRoute() {
        show(routes=true)
        tap("Pune")
        ui.onNodeWithText("Mumbai to Pune").assertExists()
        tap("Ooty")
        tap("Start and invite 2 friends")
        ui.runOnIdle { assertEquals(RelayRoute.Ooty,started.single().first.route) }
    }
    @Test fun everySettingCanBeChosenBeforeStarting() {
        show()
        press("More, Length",18);press("More, Rest days",2);press("More, Distance each run day",2)
        ui.onNodeWithText("25 days with 5 rest days. Walk or run 5 km on each of the other 20.",substring=true).assertExists()
        tap("Runs only");tap("✓ Alex");ui.onNodeWithText("Alex").assertIsNotSelected();tap("Start and invite 1 friend")
        ui.runOnIdle { assertEquals(listOf(RelayPlan(25,5,5000,true) to setOf("a")),started) }
    }
    @Test fun aRunningRelayHasNoSettingsOnlyCancelOrNew() {
        show(relay())
        ui.onNodeWithContentDescription("More, Length").assertDoesNotExist()
        tap("Cancel relay")
        ui.runOnIdle { assertTrue(answers.isEmpty()) }
        ui.onAllNodesWithText("Cancel relay").onLast().performClick()
        ui.runOnIdle { assertEquals(listOf("cancel"),answers) }
        tap("New relay")
        ui.onNodeWithText("Starting this cancels your current relay",substring=true).assertExists()
        ui.runOnIdle { assertTrue(started.isEmpty()) }
    }
    @Test fun aGuestLeavesInsteadOfCancelling() {
        show(relay(creator="a"))
        ui.onNodeWithText("Cancel relay").assertDoesNotExist()
        ui.onNodeWithText("Leave relay").assertExists()
    }
    @Test fun legacyInvitationDisclosesEarlierDays() {
        show(relay(creator="a",joined=false).copy(plan=RelayPlan(7,2),hasJoinDates=false))
        ui.onNodeWithText("including days before you join",substring=true).assertExists()
        ui.onNodeWithText("from today onward",substring=true).assertDoesNotExist()
    }
    @Test fun aLateInvitationShowsTheRemainingRestAllowance() {
        show(relay(creator="a", joined=false).copy(plan=RelayPlan(7,2)))
        ui.onNodeWithText("If you join now, runs count from today onward. Rest days left: 0.").assertExists()
        ui.onNodeWithText("Join").assertIsEnabled()
    }

    @Test fun aStaleInviteCannotBeAcceptedPastItsLastJoinDay() {
        show(relay(creator="a", joined=false).copy(plan=RelayPlan(7,1)))
        ui.onNodeWithText("The deadline to join has passed.").assertExists()
        ui.onNodeWithText("Join").assertIsNotEnabled()
    }

    @Test fun aLateRunnerSeesWhenRunsBeginCounting() {
        val guest = Runner("me", true, false, emptySet(), joinedDay=today)
        show(relay(creator="a").copy(plan=RelayPlan(7,2), team=listOf(guest)))
        ui.onNodeWithText("Your runs count from", substring=true).assertExists()
        ui.onNodeWithText("Your rest days left: 0 of 2.", substring=true).assertExists()
    }

    @Test fun anInvitationExplainsWhatFriendsSee() {
        show(relay(creator="a",joined=false))
        ui.onNodeWithText("never your distance",substring=true).assertExists()
        tap("Join")
        ui.runOnIdle { assertEquals(listOf("join"),answers) }
    }
    @Test fun realKilometresAreShownAndMissingOnesAreNotZero() {
        val meters=mutableStateOf<Map<LocalDate,Long>?>(mapOf(today to 3200L))
        ui.setContent { StrideDesign(StrideTheme.Light) { Column(Modifier.verticalScroll(rememberScrollState())) { RelayContent("me",names,emptyList(),listOf(relay()),meters.value,today) } } }
        ui.onNodeWithText("3.2 km of 5 km today").assertExists()
        ui.onNodeWithText("Maya, ran today").assertExists()
        ui.runOnIdle { meters.value=emptyMap() }
        ui.onNodeWithText("No kilometres for today yet.").assertExists()
        ui.runOnIdle { meters.value=null }
        ui.onNodeWithText("Allow distance").assertExists()
    }
    @Test fun aFinishedRelayLeavesAPostcard() {
        show(relay(mine=setOf(today),done=true))
        ui.onNodeWithText("Cancel relay").assertDoesNotExist()
        tap("Postcards (1)")
        ui.onNodeWithText("Finished by You",substring=true).assertExists()
    }
    @Test fun runsAreSentByThemselvesOncePerVisit() {
        val sent=mutableListOf<List<LocalDate>>()
        val busy=mutableStateOf(true);val ready=mutableStateOf(listOf(today))
        ui.setContent { autoCount(ready.value,busy.value) { sent.add(it) } }
        ui.runOnIdle { assertTrue(sent.isEmpty());busy.value=false }
        // A failed try leaves the same days ready.
        repeat(2) { ui.runOnIdle { busy.value=true };ui.runOnIdle { busy.value=false } }
        ui.runOnIdle { assertEquals(listOf(listOf(today)),sent);ready.value=listOf(today.minusDays(1),today) }
        ui.runOnIdle { assertEquals(2,sent.size);ready.value=emptyList() }
        ui.runOnIdle { assertEquals(2,sent.size) }
    }
    @Test fun theTutorialOpensOnceThenOnlyFromItsIcon() {
        val shown=mutableStateOf(true);var help={}
        ui.setContent { StrideDesign(StrideTheme.Light) { CompositionLocalProvider(LocalReducedMotion provides true) { if(shown.value) WithRelayGuide(true) { help=it } } } }
        ui.onNodeWithText("Make it your own").assertExists()
        repeat(3) { ui.onNodeWithText("Next").performScrollTo().performClick() }
        ui.onNodeWithText("Let’s run").performScrollTo().performClick()
        ui.runOnIdle { shown.value=false };ui.runOnIdle { shown.value=true }
        ui.onNodeWithText("How The Relay works").assertDoesNotExist()
        ui.runOnIdle { help() }
        ui.onNodeWithText("Make it your own").assertExists()
    }
    @Test fun onlyInvitationsNotify() {
        assertTrue(relayInvites(listOf(relay()),"me",names).isEmpty())
        assertTrue(relayInvites(null,"me",names).isEmpty())
        val notice=relayInvites(listOf(relay(creator="a",joined=false)),"me",names).single()
        assertEquals("Maya invited you to a relay",notice.title)
        assertTrue(notice.route in ChallengeAlerts.routes)
    }
}
