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

@PreviewTest @Preview(widthDp=360) @Composable fun FriendReactionsCard() {
    StrideDesign(StrideTheme.Dark) { Surface { Box(Modifier.padding(16.dp)) {
        ReactionPanel("Maya",FriendSignal(false,Reaction.Clap),false,{},{})
    } } }
}
