package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import app.stride.design.*
import app.stride.domain.Pillar

@Composable private fun ChartPreview(pillar: Pillar, theme: StrideTheme = StrideTheme.Midnight) {
    StrideDesign(theme) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface(color=MaterialTheme.colorScheme.background) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(24.dp)) { AnalyticsScreen(pillar) }
            }
        }
    }
}
@PreviewTest @Preview(widthDp=400,heightDp=1100) @Composable fun ActivityDark() { ChartPreview(Pillar.Activity) }
@PreviewTest @Preview(widthDp=400,heightDp=1100) @Composable fun SleepDark() { ChartPreview(Pillar.Sleep) }
@PreviewTest @Preview(widthDp=400,heightDp=1100) @Composable fun RecoveryDark() { ChartPreview(Pillar.Recovery) }
@PreviewTest @Preview(widthDp=400,heightDp=1100) @Composable fun ActivityLight() { ChartPreview(Pillar.Activity,StrideTheme.Light) }
@PreviewTest @Preview(widthDp=360,heightDp=1400,fontScale=1.5f) @Composable fun SleepLargeText() { ChartPreview(Pillar.Sleep) }
