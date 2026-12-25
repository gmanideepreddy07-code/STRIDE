package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import app.stride.design.*
import app.stride.domain.WorkoutStreak
import java.time.LocalDate
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=android.app.Application::class)
class WorkoutStreakCardTest {
    @get:Rule val ui=createComposeRule()
    @Test fun reviewPastDaysAndReplaceRestOnSync() {
        val today=LocalDate.of(2026,12,24)
        val yesterday=today.minusDays(1)
        val synced=mutableStateOf(setOf(today.minusDays(3),today))
        ui.setContent {
            StrideDesign(StrideTheme.Dark) {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    var rest by remember { mutableStateOf(emptySet<LocalDate>()) }
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        WorkoutStreakCard(WorkoutStreak(today,synced.value,rest)) { rest=if(it in rest) rest-it else rest+it }
                    }
                }
            }
        }
        fun tap(label:String)=ui.onNodeWithText(label).performScrollTo().performClick()
        ui.onNodeWithText("2 active days").assertExists()
        tap("Review days and mark rest")
        ui.onAllNodesWithText("Mark rest").assertCountEquals(2)
        ui.onAllNodesWithText("Mark rest").onLast().performScrollTo().performClick()
        ui.onNodeWithText("This week · 1 rest day").assertExists()
        tap("Undo rest")
        ui.onAllNodesWithText("Mark rest").onLast().performScrollTo().performClick()
        ui.runOnIdle { synced.value=synced.value+yesterday }
        ui.onNodeWithText("3 active days").assertExists()
        ui.onNodeWithText("Undo rest").assertDoesNotExist()
        ui.onNodeWithText("No data for 1 day",substring=true).assertExists()
        tap("Earlier")
        ui.onAllNodesWithText("Mark rest").assertCountEquals(7)
        tap("Later")
        ui.onAllNodesWithText("Mark rest").assertCountEquals(1)
    }
}
