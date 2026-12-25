package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.stride.design.*
import app.stride.domain.WorkoutStreak
import com.android.tools.screenshot.PreviewTest
import java.time.LocalDate

@PreviewTest @Preview(widthDp=360) @Composable fun WorkoutStreakDark() {
    val today=LocalDate.of(2026,12,26)
    val active=setOf(0L,2L,3L,5L,6L,7L).mapTo(mutableSetOf()) { today.minusDays(it) }
    StrideDesign(StrideTheme.Dark) {
        Surface { Box(Modifier.padding(18.dp)) {
            WorkoutStreakCard(WorkoutStreak(today,active,setOf(today.minusDays(4)))) {}
        } }
    }
}

@PreviewTest @Preview(widthDp=320,fontScale=1.35f) @Composable fun WorkoutStreakEmpty() {
    StrideDesign(StrideTheme.Light) {
        Surface { Box(Modifier.padding(18.dp)) {
            WorkoutStreakCard(WorkoutStreak(LocalDate.of(2026,12,23),emptySet(),emptySet())) {}
        } }
    }
}
