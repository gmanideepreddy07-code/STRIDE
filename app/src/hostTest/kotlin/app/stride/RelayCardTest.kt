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
class RelayCardTest {
    @get:Rule val ui=createComposeRule()
    private val today=LocalDate.of(2026,12,23)
    private val names=mapOf("me" to "You","a" to "Maya · @maya_1")
    private val history=(1L..14L).associate { today.minusDays(it) to 5000L }
    private val counted=mutableListOf<LocalDate>()
    private val joins=mutableListOf<Boolean>()
    private fun relay(vararg legs:RelayLeg,cards:List<Postcard> = emptyList())=Relay(6,legs.toList(),legs.filter { it.member=="me" }.map { it.day }.toSet()+today.minusDays(1),cards)
    private fun show(relay:Relay,steps:Map<LocalDate,Long>,connected:Boolean=true,joined:Boolean=true,message:String?=null)=ui.setContent { StrideDesign(StrideTheme.Light) { CompositionLocalProvider(LocalReducedMotion provides true) {
        Column(Modifier.verticalScroll(rememberScrollState())) { RelayCard(relay,"me",relayNames("me",names),steps,emptyMap(),connected,today,message=message,joined=joined,join={ joins.add(it) },count={ counted.add(it) }) }
    } } }
    @Test fun joiningIsOneTapAndCanBeStopped() {
        val joined=mutableStateOf(false)
        ui.setContent { StrideDesign(StrideTheme.Light) { RelayCard(relay(),"me",relayNames("me",names),history,emptyMap(),true,today,joined=joined.value,join={ joined.value=it }) } }
        ui.onNodeWithText("never your readings",substring=true).assertExists()
        ui.onNodeWithText("Join The Relay").performClick()
        ui.onNodeWithText("Join The Relay").assertDoesNotExist()
        ui.onNodeWithText("Stop counting my days").performClick()
        ui.onNodeWithText("Join The Relay").assertExists()
    }
    @Test fun aDayCountsByItselfOnceAndOnlyAfterJoining() {
        val on=mutableStateOf(false);val busy=mutableStateOf(false);val ready=mutableStateOf<LocalDate?>(today)
        ui.setContent { autoCount(on.value,ready.value,busy.value) { counted.add(it) } }
        ui.runOnIdle { assertTrue(counted.isEmpty());busy.value=true;on.value=true }
        ui.runOnIdle { assertTrue(counted.isEmpty());busy.value=false }
        // A failed try leaves the same day ready.
        repeat(2) { ui.runOnIdle { busy.value=true };ui.runOnIdle { busy.value=false } }
        ui.runOnIdle { assertEquals(listOf(today),counted);ready.value=today.minusDays(1) }
        ui.runOnIdle { assertEquals(listOf(today,today.minusDays(1)),counted) }
    }
    @Test fun friendsCountOnTheSameDay() {
        show(relay(RelayLeg("a",today),RelayLeg("me",today)),history+(today to 5000L))
        ui.onNodeWithText("Together today: You, Maya").assertExists()
        ui.onNodeWithText("2 of 6 legs run",substring=true).assertExists()
    }
    @Test fun aFailedDayCanBeTriedAgain() {
        show(relay(),history+(today to 5000L),message="Could not reach STRIDE.")
        ui.onNodeWithText("Try again").performScrollTo().performClick()
        ui.runOnIdle { assertEquals(listOf(today),counted) }
    }
    @Test fun aQuietDayShowsWhatIsUsualWithoutBlame() {
        show(relay(),history+(today to 900L))
        ui.onNodeWithText("Today counts by itself at your usual %,d steps.".format(5000)).assertExists()
    }
    @Test fun afterMyLegThereIsNothingLeftToDo() {
        show(relay(RelayLeg("me",today)),history+(today to 5000L))
        ui.onNodeWithText("Your day counted. Rest easy.").assertExists()
        ui.onNodeWithText("Try again").assertDoesNotExist()
    }
    @Test fun aFinishedWeekKeepsItsPostcard() {
        val days=(0L..2L).map { today.minusDays(it) }
        show(relay(*(days.map { RelayLeg("a",it) }+days.map { RelayLeg("me",it) }).toTypedArray(),cards=listOf(Postcard(Relays.monday(today),listOf("a","me")))),history)
        ui.onNodeWithText("You all made it to Goa!").assertExists()
        ui.onNodeWithText("Postcards (1)").performScrollTo().performClick()
        ui.onNodeWithText("Carried by You, Maya",substring=true).assertExists()
    }
    @Test fun withoutHealthAccessItOffersToConnect() {
        show(relay(),emptyMap(),connected=false)
        ui.onNodeWithText("Connect steps or sleep to join").assertExists()
    }
    @Test fun theTutorialOpensOnceThenOnlyFromItsIcon() {
        val shown=mutableStateOf(true)
        ui.setContent { StrideDesign(StrideTheme.Light) { CompositionLocalProvider(LocalReducedMotion provides true) {
            if(shown.value) WithRelayGuide(true) { help -> RelayCard(relay(),"me",relayNames("me",names),history,emptyMap(),true,today,help=help) }
        } } }
        ui.onNodeWithText("One baton, all your friends").assertExists()
        repeat(3) { ui.onNodeWithText("Next").performScrollTo().performClick() }
        ui.onNodeWithText("Make it to Goa").assertExists()
        ui.onNodeWithText("Let’s run").performScrollTo().performClick()
        ui.onNodeWithText("How The Relay works").assertDoesNotExist()
        ui.runOnIdle { shown.value=false }
        ui.runOnIdle { shown.value=true }
        ui.onNodeWithText("How The Relay works").assertDoesNotExist()
        ui.onNodeWithContentDescription("How The Relay works").performClick()
        ui.onNodeWithText("One baton, all your friends").assertExists()
        ui.onNodeWithText("Skip").performClick()
        ui.onNodeWithText("One baton, all your friends").assertDoesNotExist()
    }
    @Test fun theTutorialWaitsWhileSomethingElseIsAsked() {
        ui.setContent { StrideDesign(StrideTheme.Light) { WithRelayGuide(false) {} } }
        ui.onNodeWithText("How The Relay works").assertDoesNotExist()
    }
    @Test fun batonNoticeIsForFriendsAndStopsAfterMyLeg() {
        assertNull(batonNotice(null,"me",names,today))
        assertNull(batonNotice(relay(RelayLeg("a",today.minusDays(1))),"me",names,today))
        assertNull(batonNotice(relay(RelayLeg("a",today),RelayLeg("me",today)),"me",names,today))
        val notice=batonNotice(relay(RelayLeg("a",today)),"me",names,today)!!
        assertEquals("Maya moved the baton",notice.title)
        assertTrue(notice.route in ChallengeAlerts.routes)
    }
}
