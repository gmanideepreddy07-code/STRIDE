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
    private fun launch(empty:Boolean=false) {
        ui.setContent {
            StrideDesign(StrideTheme.Light) {
                CompositionLocalProvider(LocalReducedMotion provides true,androidx.compose.ui.platform.LocalInspectionMode provides true) {
                    var favourite by remember { mutableIntStateOf(0) }
                    val lanes=if(empty) Lanes(listOf("You"),emptyList()) else Lanes(listOf("You","Maya"),listOf("maya"),favourite,
                        board=mapOf("maya" to listOf(SharedAverage("sleep",7,day.minusDays(1).toString(),390,7,false))),
                        refresh={ events.add("refresh") },pin={ favourite=if(it==null) 0 else 1;events.add("pin:$it") },previewLoad=history)
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        CircleBoard(day,lanes,mapOf("sleep" to history,"steps" to history),Glance.Ready,
                            {events.add("access")},{ span,id -> events.add("$span:$id") },{events.add("find")})
                    }
                }
            }
        }
    }
    private fun tap(label:String)=ui.onNodeWithText(label).performScrollTo().performClick()
    @Test fun friendAndGroupRoutesKeepPeriod() {
        launch()
        ui.onNodeWithContentDescription("Refresh friends’ results").performScrollTo().performClick()
        ui.onNodeWithContentDescription("30 days").performScrollTo().performClick()
        tap("Compare")
        tap("Make favourite")
        ui.onNodeWithText("★ Maya").assertExists()
        tap("All stats  ↗")
        tap("Compare all stats  ↗")
        ui.runOnIdle { Assert.assertEquals(listOf("refresh","pin:maya","30:maya","30:"),events) }
    }
    @Test fun noFriendsRoute() {
        launch(true)
        tap("Find friends")
        ui.runOnIdle { Assert.assertEquals(listOf("find"),events) }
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
        ui.onNodeWithText("Cardio load").assertExists()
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
    @Test fun largeTypeCanOpenGroups() {
        ui.setContent {
            StrideDesign(StrideTheme.Light) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(1f,2f)) {
                    Column(Modifier.width(androidx.compose.ui.unit.Dp(320f))) {
                        SubTabs(listOf("Stats","Challenges","Groups"),0) { events.add("tab:$it") }
                    }
                }
            }
        }
        ui.onNodeWithText("Groups").assertIsDisplayed().performClick()
        ui.runOnIdle { Assert.assertEquals(listOf("tab:2"),events) }
    }
    @Test fun searchStatAndFocusFriend() {
        val rows=metrics.map { (key,_) -> listOf(60,50,80).mapIndexed { i,v ->
            SharedAverage(key,7,"2026-12-12",v,7,i==0)
        } }
        ui.setContent {
            StrideDesign(StrideTheme.Dark) {
                var focus by remember { mutableIntStateOf(0) }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    AllStats(listOf("You","Maya","Alex"),rows,7,focus=focus,choose={focus=it}) {}
                }
            }
        }
        tap("Choose stat")
        ui.onNode(hasSetTextAction()).performTextInput("REM")
        ui.onNodeWithText("REM sleep").performClick()
        tap("Maya")
        ui.onNodeWithText("Alex").assertDoesNotExist()
        tap("Everyone")
        ui.onNodeWithText("Alex").assertExists()
        tap("Compare with")
        ui.onNode(hasSetTextAction()).performTextInput("Ale")
        ui.onNode(isDialog()).assertExists()
        ui.onNode(hasText("Alex") and hasAnyAncestor(isDialog())).performClick()
        ui.onNodeWithText("Maya").assertDoesNotExist()
    }
}
