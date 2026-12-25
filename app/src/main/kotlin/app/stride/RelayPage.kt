package app.stride

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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

private val dayFormat=DateTimeFormatter.ofPattern("d MMM")

/** Everything about The Relay lives here. No other page shows it. */
@Composable internal fun RelayPage(model:OnlineAccount,data:()->Unit) {
    val me=model.session?.userId
    WithRelayGuide(ready=me!=null && model.relays!=null) { help ->
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("The Relay",Modifier.weight(1f).semantics { heading() },style=MaterialTheme.typography.headlineLarge)
            HelpButton(help)
        }
    }
    if(me==null || model.profile==null) {
        Text("Pick a distance and rest days. Carry the baton with your friends.")
        OnlineAccountScreen(model,embedded=true) {}
        return
    }
    val all=model.relays
    if(model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    model.message?.let { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite },color=MaterialTheme.colorScheme.primary) }
    if(all==null) { Text(if(model.busy) "Loading your relay…" else "The Relay is waiting for a STRIDE server update, or you’re offline. Pull down to try again.");return }
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) { while(true) { kotlinx.coroutines.delay(30000);today=LocalDate.now() } }
    val relay=Relays.current(all,me,today)
    SecureScreen()
    var loaded by remember { mutableStateOf(false) }
    LoadStatsOnReturn { loadStats(it);loaded=true }
    val ctx=LocalContext.current.applicationContext
    var runs by remember { mutableStateOf<Map<LocalDate,Long>?>(null) }
    val runsOnly=relay?.plan?.runsOnly==true
    if(runsOnly) LoadStatsOnReturn { runs=runMeters(ctx) }
    val meters=if(runsOnly) runs else allStats["distance"]
    val ready=if(relay==null) emptyList() else Relays.ready(relay,me,meters.orEmpty(),today)
    val tried=autoCount(ready,model.busy) { model.countRuns(relay!!.id,it,today) }
    if(!loaded && meters==null) { Text("Checking your kilometres…");return }
    RelayContent(me,relayNames(me,model.memberLabels),model.friends,all,meters,today,model.busy,routesAvailable=model.routesAvailable,failed=ready.isNotEmpty() && tried==ready && !model.busy,
        start={ plan,friends -> model.startRelay(plan,friends,today) },answer={ op,id -> model.answerRelay(op,id,today) },retry={ relay?.let { model.countRuns(it.id,ready,today) } },data=data)
    AlertSetting(prompt=true)
}

@Composable private fun HelpButton(help:()->Unit) {
    val c=MaterialTheme.colorScheme
    Box(Modifier.size(48.dp).clip(CircleShape).clickable(role=Role.Button,onClick=help).semantics { contentDescription="How The Relay works" },contentAlignment=Alignment.Center) {
        Box(Modifier.size(28.dp).border(1.5.dp,c.onSurfaceVariant,CircleShape),contentAlignment=Alignment.Center) {
            // The circle has a fixed size, so its mark does too.
            Text("?",Modifier.clearAndSetSemantics {},fontSize=with(LocalDensity.current) { 16.dp.toSp() },lineHeight=with(LocalDensity.current) { 18.dp.toSp() })
        }
    }
}

@Composable internal fun RelayContent(me:String,names:Map<String,String>,friends:List<String>,all:List<Relay>,meters:Map<LocalDate,Long>?,today:LocalDate,busy:Boolean=false,failed:Boolean=false,routesAvailable:Boolean=false,
    start:(RelayPlan,Set<String>)->Unit={ _,_ -> },answer:(String,String)->Unit={ _,_ -> },retry:()->Unit={},data:()->Unit={}) {
    fun name(id:String)=names[id] ?: "A teammate"
    val relay=Relays.current(all,me,today)
    // Only a relay still being run stands in the way of a new one.
    val running=relay!=null && today<=relay.ends && relay.runner(me)?.finished!=true
    var fresh by rememberSaveable(relay?.id) { mutableStateOf(false) }
    var asking by remember(relay?.id) { mutableStateOf(false) }
    Relays.invites(all,me).forEach { invite ->
        val rest = Relays.restLeft(invite, requireNotNull(invite.runner(me)), today)
        Invitation(invite, name(invite.creator), rest, running, busy, answer)
    }
    if(relay!=null) {
        RelayCard(relay,me,::name,meters,today,busy,failed,retry,data)
        if(!fresh) Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            if(running) OutlinedButton(onClick={ asking=true },enabled=!busy,modifier=Modifier.weight(1f).heightIn(min=52.dp)) { Text(if(relay.creator==me) "Cancel relay" else "Leave relay") }
            Button(onClick={ fresh=true },enabled=!busy,modifier=Modifier.weight(1f).heightIn(min=52.dp)) { Text("New relay") }
        }
    }
    if(relay==null || fresh) RelaySetup(friends,::name,today,busy,routesAvailable=routesAvailable,replaces=if(running) relay.creator==me else null,back=if(relay==null) null else {{ fresh=false }},start=start)
    val cards=Relays.postcards(all,me)
    if(cards.isNotEmpty()) Fold("Postcards (${cards.size})","relay postcards") { cards.forEach { PostcardView(it,me,::name) } }
    if(asking && relay!=null) {
        val own=relay.creator==me
        AlertDialog(onDismissRequest={ asking=false },title={ Text(if(own) "Cancel this relay?" else "Leave this relay?") },
            text={ Text(if(own) "It ends now for everyone in it, and the legs are lost. This can’t be undone." else "Your legs are removed. The others keep running. This can’t be undone.") },
            confirmButton={ TextButton(onClick={ asking=false;answer(if(own) "cancel" else "leave",relay.id) }) { Text(if(own) "Cancel relay" else "Leave relay") } },
            dismissButton={ TextButton(onClick={ asking=false }) { Text("Keep running") } })
    }
}

@Composable private fun Invitation(relay:Relay,from:String,rest:Int,running:Boolean,busy:Boolean,answer:(String,String)->Unit) {
    Column(Modifier.fillMaxWidth().innerGlass().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("$from invited you to a relay",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        Text(relay.plan.route.title)
        Text(planText(relay.plan)+" It ends on "+relay.ends.format(dayFormat)+".")
        if (rest < relay.plan.rest) {
            Text(if (rest < 0) "The deadline to join has passed."
                else if(!relay.hasJoinDates) "This server can count and show teammates your qualifying days since the relay started, including days before you join."
                else "If you join now, runs count from today onward. Rest days left: $rest.")
        }
        Text(if(running) "Leave your current relay before you join this one." else "If you join, everyone in it sees which days you ran, never your distance.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Button(onClick={ answer("join",relay.id) },enabled=!busy && !running && rest >= 0) { Text("Join") }
            TextButton(onClick={ answer("leave",relay.id) },enabled=!busy) { Text("No thanks") }
        }
    }
}

internal fun planText(plan:RelayPlan)="${plan.days} days with ${plan.rest} rest ${if(plan.rest==1) "day" else "days"}. ${if(plan.runsOnly) "Run" else "Walk or run"} ${plan.km} on each of the other ${plan.runs}."

@Composable internal fun RelaySetup(friends:List<String>,name:(String)->String,today:LocalDate,busy:Boolean,routesAvailable:Boolean=false,replaces:Boolean?=null,back:(()->Unit)?=null,start:(RelayPlan,Set<String>)->Unit) {
    val c=MaterialTheme.colorScheme
    var days by rememberSaveable { mutableIntStateOf(7) }
    var rest by rememberSaveable { mutableIntStateOf(2) }
    var km by rememberSaveable { mutableIntStateOf(3) }
    var kind by rememberSaveable { mutableIntStateOf(0) }
    var out by rememberSaveable { mutableStateOf(listOf<String>()) }
    var selected by rememberSaveable(routesAvailable) { mutableStateOf(RelayRoute.Goa) }
    val route=if(routesAvailable) selected else RelayRoute.Goa
    val plan=RelayPlan(days,rest,km*1000,kind==1,route)
    // The server takes nine.
    val chosen=friends.filter { it !in out }.take(9).toSet()
    Column(Modifier.fillMaxWidth().innerGlass().padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("Set up your relay",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        Text("Route",style=MaterialTheme.typography.titleMedium)
        if(routesAvailable) SectionPicker(RelayRoute.entries.map { it.stops.last() },route.ordinal) { selected=RelayRoute.entries[it] }
        Text(route.title,style=MaterialTheme.typography.bodyLarge)
        Stepper("Length","$days days",days,RelayPlan.DAYS) { plan.lasting(it).let { p -> days=p.days;rest=p.rest } }
        Stepper("Rest days",if(rest==1) "1 day" else "$rest days",rest,RelayPlan.restRange(days)) { rest=it }
        Stepper("Distance each run day","$km km",km,RelayPlan.KM) { km=it }
        Text("What counts",style=MaterialTheme.typography.titleMedium)
        SectionPicker(listOf("Walks and runs","Runs only"),kind) { kind=it }
        Text(if(kind==0) "Every kilometre of your day from Health Connect or Google Health." else "Only the distance inside running workouts in Health Connect. Workouts typed in by hand don’t count.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        if(friends.isNotEmpty()) {
            Text("Who’s in",style=MaterialTheme.typography.titleMedium)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                friends.forEach { id -> FilterChip(selected=id in chosen,onClick={ out=if(id in chosen) out+id else out-id },label={ Text((if(id in chosen) "✓ " else "")+name(id)) },modifier=Modifier.heightIn(min=48.dp)) }
            }
        }
        Text(planText(plan)+" Ends on "+today.plusDays(days-1L).format(dayFormat)+".",style=MaterialTheme.typography.titleMedium)
        Text("Once it starts, these settings are locked. You can only cancel it or start a new one."+when(replaces) { true -> " Starting this cancels your current relay for everyone.";false -> " Starting this leaves your current relay.";null -> "" },
            style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        Button(onClick={ start(plan,chosen) },enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) {
            Text(when(chosen.size) { 0 -> "Start on my own";1 -> "Start and invite 1 friend";else -> "Start and invite ${chosen.size} friends" })
        }
        if(back!=null) TextButton(onClick=back,modifier=Modifier.fillMaxWidth()) { Text("Back to my relay") }
    }
}

@Composable private fun Stepper(label:String,shown:String,value:Int,range:IntRange,change:(Int)->Unit) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f).semantics(mergeDescendants=true) { liveRegion=LiveRegionMode.Polite }) {
            Text(label,style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Text(shown,style=MaterialTheme.typography.titleLarge)
        }
        FilledTonalButton(onClick={ change(value-1) },enabled=value>range.first,contentPadding=PaddingValues(0.dp),modifier=Modifier.size(52.dp).semantics { contentDescription="Less, $label" }) { Text("−",Modifier.clearAndSetSemantics {},style=MaterialTheme.typography.titleLarge) }
        Spacer(Modifier.width(8.dp))
        FilledTonalButton(onClick={ change(value+1) },enabled=value<range.last,contentPadding=PaddingValues(0.dp),modifier=Modifier.size(52.dp).semantics { contentDescription="More, $label" }) { Text("+",Modifier.clearAndSetSemantics {},style=MaterialTheme.typography.titleLarge) }
    }
}

@Composable internal fun RelayCard(relay:Relay,me:String,name:(String)->String,meters:Map<LocalDate,Long>?,today:LocalDate,busy:Boolean=false,failed:Boolean=false,retry:()->Unit={},data:()->Unit={}) {
    val mine=relay.runner(me) ?: return
    val plan=relay.plan
    val legs=Relays.legs(relay);val goal=Relays.goal(relay)
    val at by animateFloatAsState(Relays.fraction(legs,goal),if(LocalReducedMotion.current) snap() else tween(900),label="baton")
    val over=today>relay.ends
    val rest=Relays.restLeft(relay,mine,today)
    Column(Modifier.fillMaxWidth().glassFace(RoundedCornerShape(24.dp),relayNight).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text(plan.route.title,Modifier.semantics { heading() },color=ink,style=MaterialTheme.typography.titleLarge)
        Text(planText(plan),color=soft,style=MaterialTheme.typography.bodyMedium)
        mine.joinedDay?.takeIf { it > relay.starts }?.let { joined ->
            Text("Your runs count from " + joined.format(dayFormat) + ". Earlier days used rest days.",
                color=soft, style=MaterialTheme.typography.bodyMedium)
        }
        Route(at,plan.route)
        Text(if(legs>=goal) "You all made it to ${plan.route.stops.last()}!" else (if(legs==0) "Ready to start in " else "The baton is in ")+Relays.stop(legs,goal,plan.route)+". $legs of $goal legs run.",
            color=ink,style=MaterialTheme.typography.titleMedium)
        when {
            mine.finished -> Text("You finished! Your postcard is below.",color=glow,style=MaterialTheme.typography.titleMedium)
            over -> Text("This relay ended on "+relay.ends.format(dayFormat)+". You have two days after the end to sync eligible runs.",color=soft,style=MaterialTheme.typography.bodyMedium)
            else -> {
                if(meters==null) {
                    Text("STRIDE can’t see your kilometres yet.",color=ink,style=MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick=data) { Text(if(plan.runsOnly) "Allow distance and exercise" else "Allow distance",color=ink) }
                } else if(today in mine.legs) Text("Today’s ${plan.km} are done. Rest easy.",color=glow,style=MaterialTheme.typography.titleMedium)
                else {
                    val done=meters[today]
                    Text(if(done==null) "No kilometres for today yet." else ChallengeKind.Distance.amount(done)+" of ${plan.km} today",color=ink,style=MaterialTheme.typography.titleMedium)
                    Box(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(ink.copy(.18f))) {
                        Box(Modifier.fillMaxWidth(((done ?: 0L).toFloat()/plan.meters).coerceIn(0f,1f)).fillMaxHeight().background(glow,CircleShape))
                    }
                }
                Text(if(rest<0) "The runs left no longer fit in the days left. You can still run for the team, or start a new relay."
                    else "Your rest days left: $rest of ${plan.rest}. Ends on "+relay.ends.format(dayFormat)+".",color=soft,style=MaterialTheme.typography.bodyMedium)
            }
        }
        if(failed) {
            Text("A run hasn’t been added yet.",color=ink,style=MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick=retry,enabled=!busy) { Text("Try again",color=ink) }
        }
        relay.team.sortedBy { it.id!=me }.forEach { who ->
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants=true) {},horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Text(name(who.id)+if(today in who.legs) ", ran today" else "",Modifier.weight(1f),color=ink)
                Text(if(!who.joined) "Invited" else if(who.finished) "Finished" else "${who.legs.size} of ${plan.runs} runs",color=if(who.finished) glow else soft)
            }
        }
        Text("Everyone sees which days you ran, never your distance.",color=soft,style=MaterialTheme.typography.bodySmall)
    }
}

/** Counts [ready] by itself, one try per set of days and visit, so being offline never becomes a loop. Returns the last days tried. */
@Composable internal fun autoCount(ready:List<LocalDate>,busy:Boolean,count:(List<LocalDate>)->Unit):List<LocalDate>? {
    var tried by remember { mutableStateOf<List<LocalDate>?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { tried=null }
    LaunchedEffect(ready,busy,tried) { if(ready.isNotEmpty() && !busy && tried!=ready) { tried=ready;count(ready) } }
    return tried
}
internal fun relayNames(me:String,labels:Map<String,String>)=labels.mapValues { it.value.substringBefore(" · @") }+(me to "You")

@Composable internal fun Route(at:Float,route:RelayRoute=RelayRoute.Goa) {
    val count=route.stops.size-1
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
            Text(route.stops.first(),color=soft,style=MaterialTheme.typography.labelMedium)
            Text(route.stops.last(),color=soft,style=MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable internal fun PostcardArt(modifier:Modifier=Modifier,route:RelayRoute=RelayRoute.Goa) {
    Canvas(modifier.fillMaxWidth().height(120.dp)) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF6A3D8F),Color(0xFFF0715B),Color(0xFFFFC46B))))
        drawCircle(Color(0xFFFFEBB0),size.height*.22f,Offset(size.width*.68f,size.height*.56f))
        fun wave(y:Float,rise:Float,shift:Float,c:Color)=drawPath(Path().apply {
            moveTo(0f,size.height);for(i in 0..40) lineTo(size.width*i/40,size.height*(y+rise*sin(i/40f*2.2f*PI.toFloat()+shift)));lineTo(size.width,size.height);close()
        },c)
        if(route==RelayRoute.Ooty) {
            wave(.42f,.16f,2f,Color(0xFF585997));wave(.56f,.12f,0f,Color(0xFF26736C));wave(.8f,.12f,3f,Color(0xFF123C46))
        } else if(route==RelayRoute.Pune) {
            wave(.5f,.12f,1f,Color(0xFF653679))
            for(i in 0..16) {
                val y=size.height*(.52f+(i*7%11)*.027f)
                drawRect(Color(0xFF302143),Offset(i*size.width/17,y),androidx.compose.ui.geometry.Size(size.width/17+1,size.height-y))
            }
        } else {
        wave(.56f,.13f,2.6f,Color(0xFF5A3569));wave(.72f,.03f,0f,Color(0xFF1F7A8C));wave(.88f,.03f,2f,Color(0xFFF6D9A0))
        }
    }
}

@Composable internal fun PostcardView(card:Relay,me:String,name:(String)->String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFF8E8)).semantics(mergeDescendants=true) {}) {
        PostcardArt(route=card.plan.route)
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
            val paper=Color(0xFF2B2233)
            Text(card.plan.route.title,color=paper,style=MaterialTheme.typography.bodySmall)
            Text("Greetings from "+card.plan.route.stops.last(),color=paper,style=MaterialTheme.typography.titleMedium)
            Text("${card.plan.runs} runs of ${card.plan.km}, from "+maxOf(card.starts, card.runner(me)?.joinedDay ?: card.starts).format(DateTimeFormatter.ofPattern("d MMM yyyy")),color=paper,style=MaterialTheme.typography.bodySmall)
            Text("Finished by "+card.team.filter { it.finished }.sortedBy { it.id!=me }.joinToString { name(it.id) },color=paper,style=MaterialTheme.typography.bodyMedium)
        }
    }
}
