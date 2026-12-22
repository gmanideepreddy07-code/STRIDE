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
    GuideStep("One baton, all your friends","Each week you and your friends carry one baton from ${Relays.stops.first()} to ${Relays.stops.last()}. Everyone’s days count at the same time, so there are no turns.",0f),
    GuideStep("Your usual day is enough","Join once. Then each day you reach your own usual steps or sleep moves the baton one leg by itself. If you and a friend both do it, that’s two legs. Friends see that you ran, never your readings.",.4f),
    GuideStep("Days off are fine","Each person adds up to one leg a day. If you miss a day, the baton waits. It never goes back. Open STRIDE today or tomorrow for a day to count.",.8f),
    GuideStep("Make it to ${Relays.stops.last()}","Arrive by Sunday and everyone who ran a leg gets a postcard and ${Challenges.XP} XP. A new race starts on Monday.",1f))

/** Opens once by itself when [ready], then only when [content] asks. */
@Composable internal fun WithRelayGuide(ready:Boolean,content:@Composable (help:()->Unit)->Unit) {
    val ctx=LocalContext.current.applicationContext
    val prefs=remember { ctx.getSharedPreferences("stride_relay",Context.MODE_PRIVATE) }
    var seen by remember { mutableStateOf(prefs.getBoolean("guide_seen",false)) }
    var asked by rememberSaveable { mutableStateOf(false) }
    content { asked=true }
    if(asked || (ready && !seen)) Dialog(onDismissRequest={ prefs.edit().putBoolean("guide_seen",true).apply();seen=true;asked=false }) {
        RelayGuide { prefs.edit().putBoolean("guide_seen",true).apply();seen=true;asked=false }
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
