package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.stride.design.*
import app.stride.domain.*
import com.android.tools.screenshot.PreviewTest
import java.time.*

@Composable private fun HistoryFixture() {
    val history=HealthHistory((0..6).map { i -> HealthDay(LocalDate.of(2026,12,2).plusDays(i.toLong()),mapOf(HealthMetric.Steps to if(i==3) null else (4000L+i*350),HealthMetric.SleepMinutes to if(i==4) null else 450L)) },HealthMetric.entries.toSet(),Instant.parse("2026-12-08T12:00:00Z"),ZoneId.of("Asia/Kolkata"))
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
            Text("SYNTHETIC PREVIEW FIXTURE",style=MaterialTheme.typography.labelSmall)
            androidx.compose.runtime.CompositionLocalProvider(LocalReducedMotion provides true) { HealthHistoryContent(history) }
        } }
    }
}
@PreviewTest @Preview(widthDp=400,heightDp=1100) @Composable fun HealthHistoryPhone() { HistoryFixture() }
@PreviewTest @Preview(widthDp=360,heightDp=1200,fontScale=1.5f) @Composable fun HealthHistoryLargeText() { HistoryFixture() }

@PreviewTest @Preview(widthDp=360,heightDp=1500,fontScale=1.3f) @Composable fun AllHealthAccessPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text("SYNTHETIC PERMISSION PREVIEW",style=MaterialTheme.typography.labelSmall)
            HealthAccessChoices(healthDataCatalog.map { it.permission }.toSet(),emptySet(),emptySet(),false) {}
            Button(onClick={}) { Text("Choose access in Android") }
        } }
    }
}
