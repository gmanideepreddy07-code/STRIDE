package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import app.stride.design.*
import app.stride.domain.SharedAverage
import java.time.LocalDate
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=android.app.Application::class)
@LooperMode(LooperMode.Mode.PAUSED)
class CircleFlowTest {
    @get:Rule val ui=createComposeRule()
    private val day=LocalDate.of(2026,12,13)
    private val events=mutableListOf<String>()
    private val history=(1L..30L).associate { day.minusDays(it) to 420L }
    private fun launch(empty:Boolean=false,readings:Boolean=true) {
        ui.setContent {
            StrideDesign(StrideTheme.Light) {
                CompositionLocalProvider(LocalReducedMotion provides true,androidx.compose.ui.platform.LocalInspectionMode provides true) {
                    var favourite by remember { mutableIntStateOf(0) }
                    val lanes=if(empty) Lanes(listOf("You"),emptyList()) else Lanes(listOf("You","Maya"),listOf("maya"),favourite,
                        board=mapOf("maya" to listOf(SharedAverage("sleep",7,day.minusDays(1).toString(),390,7,false))),
                        refresh={ events.add("refresh") },pin={ favourite=if(it==null) 0 else 1;events.add("pin:$it") },previewLoad=history)
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        CircleBoard(day,lanes,if(readings) mapOf("sleep" to history,"steps" to history) else emptyMap(),Glance.Ready,
                            {events.add("access")},null,{events.add("find")})
                    }
                }
            }
        }
    }
    private fun tap(label:String)=ui.onNodeWithText(label).performScrollTo().performClick()
    @Test fun scrollToAllStatsWithoutLeavingHome() {
        launch()
        ui.onNodeWithContentDescription("Refresh friends’ results").performScrollTo().performClick()
        ui.onNodeWithContentDescription("30 days").performScrollTo().performClick()
        tap("Compare")
        tap("Make favourite")
        ui.onAllNodesWithText("★ Maya").assertCountEquals(2)
        ui.onNodeWithText("Maya’s stats").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Last 30 complete days").assertExists()
        ui.onNodeWithText("Everyone").performScrollTo().performClick()
        ui.onNodeWithText("Zone 5").performScrollTo().assertIsDisplayed()
        ui.onNodeWithText("Compare all stats  ↗").assertDoesNotExist()
        ui.runOnIdle { Assert.assertEquals(listOf("refresh","pin:maya"),events) }
    }
    @Test fun noFriendsRoute() {
        launch(true)
        tap("Find friends")
        ui.runOnIdle { Assert.assertEquals(listOf("find"),events) }
    }
    @Test fun withoutReadingsHomeOffersOneClearWayToConnect() {
        launch(empty=true,readings=false)
        ui.onNodeWithText("Check health access").assertDoesNotExist()
        tap("Connect your health data")
        ui.runOnIdle { Assert.assertEquals(listOf("access"),events) }
    }
    @Test fun focusSleepScrubChartAndReturn() {
        launch()
        ui.onAllNodesWithText("Sleep").onFirst().performScrollTo().performClick()
        val chart=ui.onNodeWithContentDescription("Your sleep by day")
        chart.performScrollTo().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.SetProgress) { it(0f) }
        chart.assert(SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.ProgressBarRangeInfo,
            androidx.compose.ui.semantics.ProgressBarRangeInfo(0f,0f..6f,5)))
        tap("Show all")
        chart.assertDoesNotExist()
    }
    @Test fun editVisibilityAndRestore() {
        launch(true)
        tap("Edit")
        ui.onAllNodes(isToggleable()).onFirst().performClick()
        ui.onNodeWithText("Done").performClick()
        ui.onNodeWithText("Cardio load").assertDoesNotExist()
        tap("Edit")
        ui.onAllNodes(isToggleable()).onFirst().performClick()
        ui.onNodeWithText("Done").performClick()
        ui.onAllNodesWithText("Cardio load").assertCountEquals(2)
    }
    @Test fun openAppFromReleaseNotes() {
        ui.setContent {
            StrideDesign(StrideTheme.Dark) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    ReleaseOverview(true) { events.add("open") }
                }
            }
        }
        tap("Open STRIDE")
        ui.runOnIdle { Assert.assertEquals(listOf("open"),events) }
    }
    @Test fun largeTypeCanOpenChallenges() {
        ui.setContent {
            StrideDesign(StrideTheme.Light) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(1f,2f)) {
                    Column(Modifier.width(androidx.compose.ui.unit.Dp(320f))) {
                        SubTabs(listOf("Stats","Challenges (2)"),0) { events.add("tab:$it") }
                    }
                }
            }
        }
        ui.onNodeWithText("Challenges (2)").assertIsDisplayed().performClick()
        ui.runOnIdle { Assert.assertEquals(listOf("tab:1"),events) }
    }
}
