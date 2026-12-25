package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.stride.design.*
import app.stride.domain.WeekRecap
import com.android.tools.screenshot.PreviewTest
import java.time.LocalDate

private val sampleWeek=WeekRecap(LocalDate.of(2026,12,14),5,460,448,8120,7930)
private val sampleResults=listOf(2,1,1)

@PreviewTest @Preview(widthDp=360) @Composable fun WeeklyRecapCard() {
    StrideDesign(StrideTheme.Light) {
        Surface { Column(Modifier.padding(20.dp)) { RecapCard(sampleWeek,sampleResults) } }
    }
}

@PreviewTest @Preview(widthDp=336,heightDp=630) @Composable fun WeeklyRecapPreview() {
    StrideDesign(StrideTheme.Dark) {
        Surface { RecapShare(sampleWeek,sampleResults) {} }
    }
}
