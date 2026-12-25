package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.stride.design.*
import app.stride.domain.*
import com.android.tools.screenshot.PreviewTest
import java.time.LocalDate

@PreviewTest @Preview(widthDp=350) @Composable fun RelayRoutesCards() {
    StrideDesign(StrideTheme.Light) {
        Surface { Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            RelayRoute.entries.forEach { route ->
                PostcardView(Relay("sample","me",LocalDate.of(2026,12,14),RelayPlan(route=route),false,
                    listOf(Runner("me",true,true,emptySet()))),"me") { "You" }
            }
        } }
    }
}

@PreviewTest @Preview(widthDp=360) @Composable fun RelayGoaOnly() {
    StrideDesign(StrideTheme.Light) {
        Surface { RelaySetup(emptyList(),{ it },LocalDate.of(2026,12,25),false) { _,_ -> } }
    }
}
