package app.stride

import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.stride.domain.*

private data class GuideStep(val title:String,val text:String,val at:Float)
private val guide=listOf(
    GuideStep("Make it your own","Choose how many days, how many rest days and how far to go on each run day. Then pick the friends who carry the baton with you.",0f),
    GuideStep("Real kilometres only","STRIDE checks your distance in Health Connect or Google Health. Reach it and the day counts by itself, for you and your friends at the same time.",.4f),
    GuideStep("Rest days are part of it","Everyone uses their own rest days whenever they like. The baton never goes back. If you forget to open this tab, STRIDE adds your runs next time.",.8f),
    GuideStep("Make it to ${Relays.stops.last()}","Do all your runs in time for a postcard and ${Challenges.XP} XP. Settings lock at the start: after that you can only cancel or start a new relay.",1f))

/** Opens once by itself when [ready], then only when [content] asks. */
@Composable internal fun WithRelayGuide(ready:Boolean,content:@Composable (help:()->Unit)->Unit) {
    val ctx=LocalContext.current.applicationContext
    val prefs=remember { ctx.getSharedPreferences("stride_relay",Context.MODE_PRIVATE) }
    var seen by remember { mutableStateOf(prefs.getBoolean("custom_guide_seen",false)) }
    var asked by rememberSaveable { mutableStateOf(false) }
    content { asked=true }
    if(asked || (ready && !seen)) Dialog(onDismissRequest={ prefs.edit().putBoolean("custom_guide_seen",true).apply();seen=true;asked=false }) {
        RelayGuide { prefs.edit().putBoolean("custom_guide_seen",true).apply();seen=true;asked=false }
    }
}

@Composable internal fun RelayGuide(start:Int=0,close:()->Unit) {
    var step by rememberSaveable { mutableIntStateOf(start) }
    val now=guide[step]
    val last=step==guide.lastIndex
    val at by animateFloatAsState(now.at,if(LocalReducedMotion.current) snap() else tween(900),label="guide baton")
    val c=MaterialTheme.colorScheme
    Surface(shape=RoundedCornerShape(28.dp),color=c.surface) {
        Column(Modifier.widthIn(max=420.dp).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("How The Relay works",Modifier.weight(1f).semantics { heading() },style=MaterialTheme.typography.titleMedium,color=c.onSurfaceVariant)
                TextButton(onClick=close) { Text(if(last) "Close" else "Skip") }
            }
            if(last) PostcardArt(Modifier.clip(RoundedCornerShape(20.dp)))
            else Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(relayNight).padding(14.dp)) { Route(at) }
            // Read out again on each step.
            Column(Modifier.semantics(mergeDescendants=true) { liveRegion=LiveRegionMode.Polite },verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(now.title,style=MaterialTheme.typography.headlineSmall)
                Text(now.text,style=MaterialTheme.typography.bodyLarge)
            }
            Text("${step+1} of ${guide.size}",style=MaterialTheme.typography.labelLarge,color=c.onSurfaceVariant)
            Button(onClick={ if(last) close() else step++ },modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text(if(last) "Let’s run" else "Next") }
            if(step>0) TextButton(onClick={ step-- },modifier=Modifier.fillMaxWidth()) { Text("Back") }
        }
    }
}
