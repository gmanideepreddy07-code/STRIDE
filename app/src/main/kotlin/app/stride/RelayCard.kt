package app.stride

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.*

private val ink=Color.White
private val soft=Color(0xFFD9D3EC)
private val glow=Color(0xFFDEFF86)
internal val relayNight=Brush.linearGradient(listOf(Color(0xFF3B2A66),Color(0xFF1F2A44)))

/** Home's shared race. Null [relay] means the server has no answer yet, so nothing is shown. */
@Composable internal fun RelaySection(model:OnlineAccount,history:HealthHistory?,today:LocalDate,data:()->Unit) {
    val me=model.session?.userId ?: return
    val relay=model.relay ?: return
    val days=statDays(history,allStats)
    val ctx=LocalContext.current.applicationContext
    val prefs=remember { ctx.getSharedPreferences("stride_relay",android.content.Context.MODE_PRIVATE) }
    // Friends see that this person was active, so their days only count by themselves after they join.
    var joined by remember(me) { mutableStateOf(prefs.getBoolean("joined_$me",false)) }
    fun join(value:Boolean) { prefs.edit().putBoolean("joined_$me",value).apply();joined=value }
    val steps=days["steps"].orEmpty();val sleep=days["sleep"].orEmpty()
    val ready=Relays.ready(relay,steps,sleep,today)
    fun count(day:LocalDate)=model.countDay(day,today)
    val tried=autoCount(joined && relay.goal!=null,ready,model.busy,::count)
    // The sharing question comes first, so a new person never meets two dialogs at once.
    WithRelayGuide(ready=relay.goal!=null && StatSharing.choice(ctx,me)!=null) { help ->
        RelayCard(relay,me,relayNames(me,model.memberLabels),steps,sleep,"steps" in days || "sleep" in days,today,model.busy,
            if(tried==null) null else model.message ?: if(tried==ready && !model.busy) "Your day hasn’t been added yet." else null,joined,::join,::count,data,help)
    }
}
/** Counts [ready] by itself, one try per day and visit, so being offline never becomes a loop. Returns the last day tried. */
@Composable internal fun autoCount(on:Boolean,ready:LocalDate?,busy:Boolean,count:(LocalDate)->Unit):LocalDate? {
    var tried by remember { mutableStateOf<LocalDate?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { tried=null }
    LaunchedEffect(on,ready,busy,tried) { if(on && ready!=null && !busy && tried!=ready) { tried=ready;count(ready) } }
    return tried
}
internal fun relayNames(me:String,labels:Map<String,String>)=labels.mapValues { it.value.substringBefore(" · @") }+(me to "You")

@Composable internal fun RelayCard(relay:Relay,me:String,names:Map<String,String>,steps:Map<LocalDate,Long>,sleep:Map<LocalDate,Long>,connected:Boolean,today:LocalDate,busy:Boolean=false,
    message:String?=null,joined:Boolean=true,join:(Boolean)->Unit={},count:(LocalDate)->Unit={},data:()->Unit={},help:()->Unit={}) {
    val goal=relay.goal ?: return
    val legs=relay.legs.size
    val finished=legs>=goal
    val target=Relays.fraction(legs,goal)
    val at by animateFloatAsState(target,if(LocalReducedMotion.current) snap() else tween(900),label="baton")
    fun name(id:String)=names[id] ?: "A friend"
    Column(Modifier.fillMaxWidth().glassFace(RoundedCornerShape(24.dp),relayNight).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Row {
            Column(Modifier.weight(1f).semantics(mergeDescendants=true) {}) {
                Text("The Relay",Modifier.semantics { heading() },color=ink,style=MaterialTheme.typography.titleLarge)
                Text(Relays.route,color=soft,style=MaterialTheme.typography.bodyMedium)
            }
            Box(Modifier.size(48.dp).clip(CircleShape).clickable(role=Role.Button,onClick=help).semantics { contentDescription="How The Relay works" },contentAlignment=Alignment.Center) {
                Box(Modifier.size(28.dp).border(1.5.dp,soft,CircleShape),contentAlignment=Alignment.Center) {
                    // The circle has a fixed size, so its mark does too.
                    Text("?",Modifier.clearAndSetSemantics {},color=ink,fontSize=with(LocalDensity.current) { 16.dp.toSp() },lineHeight=with(LocalDensity.current) { 18.dp.toSp() })
                }
            }
        }
        Route(at)
        Text(if(finished) "You all made it to ${Relays.stops.last()}!" else (if(legs==0) "Ready to start in " else "The baton is in ")+Relays.stop(legs,goal)+". $legs of $goal legs run.",
            color=ink,style=MaterialTheme.typography.titleMedium)
        val runners=relay.legs.filter { it.day==today }.sortedBy { it.member!=me }.map { name(it.member) }
        if(runners.isNotEmpty()) Text((if(runners.size>1) "Together today: " else "Counted today: ")+runners.joinToString(),color=soft,style=MaterialTheme.typography.bodyMedium)
        val ready=Relays.ready(relay,steps,sleep,today)
        when {
            !connected -> OutlinedButton(onClick=data) { Text("Connect steps or sleep to join",color=ink) }
            !joined -> Button(onClick={ join(true) },enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),
                colors=ButtonDefaults.buttonColors(containerColor=glow,contentColor=lagoon,disabledContainerColor=glow.copy(.45f),disabledContentColor=lagoon)) {
                Text("Join The Relay")
            }
            ready!=null -> if(busy || message==null) Text("Adding your day…",color=soft,style=MaterialTheme.typography.bodyMedium)
                else OutlinedButton(onClick={ count(ready) }) { Text("Try again",color=ink) }
            today in relay.mine -> Text("Your day counted. Rest easy.",color=glow,style=MaterialTheme.typography.titleMedium)
            else -> Text(waitingText(steps,sleep,today),color=soft,style=MaterialTheme.typography.bodyMedium)
        }
        if(message!=null) Text(message,Modifier.semantics { liveRegion=LiveRegionMode.Polite },color=ink,style=MaterialTheme.typography.bodyMedium)
        if(!joined) Text("Your usual days then count by themselves, alongside your friends’. They see that you ran, never your readings.",
            color=soft,style=MaterialTheme.typography.bodySmall)
        else if(connected) TextButton(onClick={ join(false) },contentPadding=PaddingValues(0.dp)) { Text("Stop counting my days",color=soft) }
        // The fold's own colours follow the theme, so it sits on the page colour rather than on the night sky.
        if(relay.postcards.isNotEmpty()) Surface(shape=RoundedCornerShape(18.dp)) { Column(Modifier.padding(horizontal=14.dp).padding(bottom=6.dp)) {
            Fold("Postcards (${relay.postcards.size})","relay postcards") { relay.postcards.forEach { PostcardView(it,me,::name) } }
        } }
    }
}

/** Sleep is only offered while last night has no reading; it can't be changed once it is over. */
internal fun waitingText(steps:Map<LocalDate,Long>,sleep:Map<LocalDate,Long>,today:LocalDate):String {
    val walk=Relays.target(steps,today)
    val rest=if(today in sleep) null else Relays.target(sleep,today)
    val ways=listOfNotNull(walk?.let { "%,d steps".format(it) },rest?.let { CompareStats.sleepLabel(it.toInt())+" of sleep" })
    return if(ways.isEmpty()) "Your steps or sleep today will count by themselves." else "Today counts by itself at your usual "+ways.joinToString(" or ")+"."
}

@Composable internal fun Route(at:Float) {
    val count=Relays.stops.size-1
    Column(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
        Canvas(Modifier.fillMaxWidth().height(84.dp)) {
            val edge=14.dp.toPx()
            fun point(f:Float)=Offset(edge+(size.width-2*edge)*f,size.height*(.5f-.27f*sin(f*2.4f*PI.toFloat())))
            fun line(to:Float)=Path().apply {
                moveTo(point(0f).x,point(0f).y)
                for(i in 1..60) { val f=to*i/60;lineTo(point(f).x,point(f).y) }
            }
            drawPath(line(1f),ink.copy(.28f),style=Stroke(4.dp.toPx(),cap=StrokeCap.Round,pathEffect=PathEffect.dashPathEffect(floatArrayOf(1f,10.dp.toPx()))))
            if(at>0f) drawPath(line(at),glow,style=Stroke(5.dp.toPx(),cap=StrokeCap.Round,join=StrokeJoin.Round))
            for(i in 0..count) {
                val f=i.toFloat()/count
                val here=at>=f-.001f
                drawCircle(lagoon,8.dp.toPx(),point(f))
                drawCircle(if(here) glow else soft,5.dp.toPx(),point(f),style=if(here) Fill else Stroke(2.dp.toPx()))
            }
            val p=point(at)
            rotate(-38f,p) {
                val w=30.dp.toPx();val h=11.dp.toPx()
                drawRoundRect(lagoon,Offset(p.x-w/2-3,p.y-h/2-3),Size(w+6,h+6),CornerRadius(h))
                drawRoundRect(Color(0xFFFF7A59),Offset(p.x-w/2,p.y-h/2),Size(w,h),CornerRadius(h/2))
                drawRect(ink,Offset(p.x-w*.22f,p.y-h/2),Size(w*.12f,h))
                drawRect(ink,Offset(p.x+w*.10f,p.y-h/2),Size(w*.12f,h))
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            Text(Relays.stops.first(),color=soft,style=MaterialTheme.typography.labelMedium)
            Text(Relays.stops.last(),color=soft,style=MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable internal fun PostcardArt(modifier:Modifier=Modifier) {
    Canvas(modifier.fillMaxWidth().height(120.dp)) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF6A3D8F),Color(0xFFF0715B),Color(0xFFFFC46B))))
        drawCircle(Color(0xFFFFEBB0),size.height*.22f,Offset(size.width*.68f,size.height*.56f))
        fun wave(y:Float,rise:Float,shift:Float,c:Color)=drawPath(Path().apply {
            moveTo(0f,size.height);for(i in 0..40) lineTo(size.width*i/40,size.height*(y+rise*sin(i/40f*2.2f*PI.toFloat()+shift)));lineTo(size.width,size.height);close()
        },c)
        wave(.56f,.13f,2.6f,Color(0xFF5A3569));wave(.72f,.03f,0f,Color(0xFF1F7A8C));wave(.88f,.03f,2f,Color(0xFFF6D9A0))
    }
}

@Composable internal fun PostcardView(card:Postcard,me:String,name:(String)->String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFF8E8)).semantics(mergeDescendants=true) {}) {
        PostcardArt()
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
            val paper=Color(0xFF2B2233)
            Text("Greetings from "+Relays.stops.last(),color=paper,style=MaterialTheme.typography.titleMedium)
            Text("Week of "+card.week.format(DateTimeFormatter.ofPattern("d MMM yyyy")),color=paper,style=MaterialTheme.typography.bodySmall)
            Text("Carried by "+card.runners.sortedBy { it!=me }.joinToString(transform=name),color=paper,style=MaterialTheme.typography.bodyMedium)
        }
    }
}
