package app.stride

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.stride.domain.PersonalXp
import app.stride.domain.Progression
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.semantics.*

@Composable fun SportPhoto(track:Boolean,modifier:Modifier) {
    val mono=app.stride.design.LocalStrideTheme.current==app.stride.design.StrideTheme.Mono
    Image(painterResource(if(track) R.drawable.track else R.drawable.sprint),null,
        modifier=modifier,contentScale=ContentScale.Crop,alignment=Alignment.TopCenter,
        colorFilter=if(mono) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null)
}

@Composable fun CoverTitle(text:String,modifier:Modifier=Modifier,size:Int=38) {
    Text(if(text=="WEEKLY XP") "Weekly XP" else if(text.any { it.isLetter() } && text.length>4) text.lowercase().replaceFirstChar { it.uppercase() } else text,modifier,color=Color.White,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.displaySmall,
        fontSize=size.sp,lineHeight=(size+3).sp,letterSpacing=(-1).sp)
}

@Composable fun PhotoHeader(title:String,track:Boolean=true,tall:Boolean=false) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color.Black)) {
        SportPhoto(track,Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Black.copy(.08f),Color.Black.copy(.88f)))))
        Column(Modifier.heightIn(min=if(tall) 242.dp else 154.dp).padding(20.dp),verticalArrangement=Arrangement.Bottom) {
            CoverTitle(title)
        }
    }
}

@Composable fun PulseArt() {
    val t=revealProgress("pulse")
    val endpoint=app.stride.design.LocalStrideTheme.current.series[1]
    val color=MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(106.dp).clipToBounds()) {
        repeat(44) { n ->
            val path=Path()
            for(i in 0..150) {
                val x=i/150f
                val wave=exp(-((x-.56f)*(x-.56f))*21f)
                val y=.45f+.004f*n+wave*(.33f*sin(x*16f+n*.047f+2*t)+.12f*cos(x*23f-n*.066f))
                if(i==0) path.moveTo(0f,y*size.height) else path.lineTo(x*size.width,y*size.height)
            }
            drawPath(path,lerp(color,endpoint,n/44f).copy(alpha=.72f),style=Stroke(.75.dp.toPx()))
        }
    }
}

@Composable fun Wordmark(onPhoto:Boolean=false) {
    val accent=MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
        Canvas(Modifier.size(26.dp,21.dp)) {
            repeat(3) { i ->
                val x=size.width*i*.28f
                drawLine(accent.copy(alpha=1f-i*.22f),Offset(x,size.height*.9f),Offset(x+size.width*.35f,size.height*(.4f-i*.16f)),4.dp.toPx())
            }
        }
        Text("STRIDE",Modifier.padding(start=9.dp),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,letterSpacing=1.sp)
        LocalFindTask.current?.let { find ->
            Spacer(Modifier.weight(1f))
            TextButton(onClick=find,modifier=Modifier.heightIn(min=48.dp).semantics { contentDescription="Find a task" },
                colors=ButtonDefaults.textButtonColors(containerColor=if(onPhoto) Color.Black.copy(.68f) else MaterialTheme.colorScheme.surface),
                contentPadding=PaddingValues(horizontal=15.dp)) {
                val ink=if(onPhoto) Color.White else MaterialTheme.colorScheme.onSurface
                Canvas(Modifier.size(17.dp)) {
                    drawCircle(ink,size.width*.32f,Offset(size.width*.4f,size.height*.4f),style=Stroke(1.8.dp.toPx()))
                    drawLine(ink,Offset(size.width*.64f,size.height*.64f),Offset(size.width*.94f,size.height*.94f),1.9.dp.toPx(),StrokeCap.Round)
                }
                Text("Find",Modifier.padding(start=7.dp),color=ink)
            }
        }
    }
}

@Composable fun ActionTile(index:Int,title:String,description:String,click:()->Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick=click).padding(horizontal=14.dp,vertical=12.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(15.dp)) {
        Box(Modifier.size(38.dp).background(MaterialTheme.colorScheme.primary.copy(.11f),RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center) { NavGlyph(index,true) }
        Column(Modifier.weight(1f)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            if(description.isNotBlank()) Text(description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("›",Modifier.clearAndSetSemantics {},fontSize=24.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable fun Fold(title:String,stateKey:String=title,content:@Composable ()->Unit) {
    var expanded by rememberSaveable(stateKey) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color=MaterialTheme.colorScheme.onSurface.copy(.12f))
        Row(Modifier.fillMaxWidth().semantics { stateDescription=if(expanded) "Expanded" else "Collapsed" }.clickable { expanded=!expanded }.heightIn(min=48.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
            Text(if(expanded) "⌃" else "⌄",Modifier.clearAndSetSemantics {},fontSize=22.sp,color=MaterialTheme.colorScheme.primary)
        }
        if(LocalReducedMotion.current) { if(expanded) content() } else androidx.compose.animation.AnimatedVisibility(visible=expanded) { Column(verticalArrangement=Arrangement.spacedBy(10.dp)) { content() } }
    }
}

@Composable fun Dashboard(previewProgress:PersonalXp?=null,compare:()->Unit={},health:()->Unit) {
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val preview=LocalInspectionMode.current
    var xp by remember { mutableStateOf<PersonalXp?>(null) }
    var failed by remember { mutableStateOf(false) }
    val revision=PrivateHealthStore.revision.intValue
    if(!preview) {
        LaunchedEffect(lifecycle,revision) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    xp=PrivateHealthStore(context).progress() ?: PersonalXp()
                    failed=false
                    kotlinx.coroutines.awaitCancellation()
                } catch(e:kotlinx.coroutines.CancellationException) { throw e }
                catch(e:Exception) { failed=true }
                finally { xp=null }
            }
        }
    }
    val value=if(preview) previewProgress else xp
    val palette=MaterialTheme.colorScheme
    var date by remember { mutableStateOf(if(preview) LocalDate.of(2026,12,13) else LocalDate.now()) }
    if(!preview) LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while(true) { date=LocalDate.now();kotlinx.coroutines.delay(30000) }
        }
    }
    val visible=value ?: PersonalXp()
    var picked by remember(value,date) { mutableStateOf<LocalDate?>(null) }
    val next=Progression.threshold(visible.level+1)
    val start=Progression.threshold(visible.level)
    val progress=revealProgress(visible.total)
    val compact=androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height < with(androidx.compose.ui.platform.LocalDensity.current){760.dp.toPx()}
    Box(Modifier.fillMaxWidth().background(Color.Black)) {
        SportPhoto(false,Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(0f to Color.Black.copy(.76f),.22f to Color.Black.copy(.28f),.46f to Color.Transparent,.68f to Color.Black.copy(.70f),1f to Color.Black.copy(.95f))))
        Column(Modifier.fillMaxWidth().padding(horizontal=22.dp)) {
            Row(Modifier.fillMaxWidth().padding(top=16.dp),verticalAlignment=Alignment.CenterVertically) {
                CompositionLocalProvider(LocalContentColor provides Color.White) { Box(Modifier.weight(1f)) { Wordmark(onPhoto=true) } }
            }
            Spacer(Modifier.height(if(compact) 40.dp else 66.dp))
            Column(Modifier.padding(bottom=20.dp)) {
                Text(date.format(DateTimeFormatter.ofPattern("EEEE, d MMM")),style=MaterialTheme.typography.titleSmall,color=Color.White)
                CoverTitle("Your week",size=32)
            }
        }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Button(onClick=compare,modifier=Modifier.fillMaxWidth().heightIn(min=56.dp),shape=RoundedCornerShape(18.dp)) {
            Text("Compare with friends",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
            Text("→",Modifier.clearAndSetSemantics {},fontSize=22.sp)
        }
        Surface(shape=RoundedCornerShape(20.dp),color=palette.surface) {
            ActionTile(1,"Steps and sleep","View your history or import data",health)
        }
        if(failed) Text("Saved days are unavailable. Open Health to check your progress.")
        else if(value==null && !preview) Text("Checking saved days…")
        else {
            WeeklyGoal(visible,date)
            Fold("Saved days and XP") {
                Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    if(value!=null) LinearProgressIndicator(progress={progress*(visible.total-start)/(next-start)},modifier=Modifier.fillMaxWidth().height(6.dp),trackColor=palette.onSurface.copy(.17f))
                    Text("${visible.total} XP · Level ${visible.level} · ${Progression.rank(visible.level)}",style=MaterialTheme.typography.titleMedium)
                    Text("${next-visible.total} XP to level ${visible.level+1}",style=MaterialTheme.typography.bodyMedium,color=palette.onSurfaceVariant)
                }
                Surface(shape=RoundedCornerShape(22.dp),color=palette.surface) {
                    Column(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                            Text("Last 7 days",modifier=Modifier.weight(1f),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
                            val count=(6 downTo 0).count { date.minusDays(it.toLong()) in visible.dates }
                            Text(if(visible.dates.isEmpty()) "No saved days" else "+"+(count*PersonalXp.DAILY)+" XP",style=MaterialTheme.typography.labelSmall,color=palette.primary)
                        }
                        val scale=androidx.compose.ui.platform.LocalDensity.current.fontScale
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val columns=when {
                            maxWidth>=48.dp*scale.coerceAtLeast(1f)*7 -> 7
                            maxWidth>=44.dp*scale.coerceAtLeast(1f)*4 -> 4
                            else -> 3
                        }
                        val cell=(maxWidth/columns)-0.4.dp
                        FlowRow(Modifier.fillMaxWidth(),maxItemsInEachRow=columns,horizontalArrangement=Arrangement.Center,
                            verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            for(i in 6 downTo 0) {
                                val day=date.minusDays(i.toLong())
                                val earned=day in visible.dates
                                Column(Modifier.width(cell).heightIn(min=70.dp).clip(RoundedCornerShape(12.dp))
                                    .background(if(picked==day) palette.primary.copy(.13f) else Color.Transparent)
                                    .selectable(selected=picked==day,role=Role.Button) { picked=if(picked==day) null else day }
                                    .semantics(mergeDescendants=true) {contentDescription=day.format(DateTimeFormatter.ofPattern("EEEE d MMMM"))+if(earned) ", 50 XP saved" else ", no saved XP"},horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                    Text(day.format(DateTimeFormatter.ofPattern("EEE")),style=MaterialTheme.typography.labelSmall,color=palette.onSurfaceVariant)
                                    Box(Modifier.size(32.dp*scale.coerceAtLeast(1f)).background(if(earned) palette.primary else if(i==0) palette.onSurface else palette.onSurface.copy(.065f),RoundedCornerShape(50)),contentAlignment=Alignment.Center) {
                                        Text(day.dayOfMonth.toString(),fontSize=13.sp,fontWeight=FontWeight.Bold,color=if(earned) palette.onPrimary else if(i==0) palette.surface else palette.onSurface)
                                    }
                                    if(earned) Text("+50",style=MaterialTheme.typography.labelSmall,color=palette.primary)
                                    else Spacer(Modifier.height(16.dp))
                                }
                            }
                        }
                        }
                        picked?.let { day ->
                            val saved=day in visible.dates
                            Text(day.format(DateTimeFormatter.ofPattern("d MMM"))+" · "+when {
                                saved -> "50 XP saved. Another import won’t count this day twice."
                                value==null -> "No saved progress. Choose Save XP after importing."
                                else -> "No saved XP. Rest days don’t cost points."
                            },Modifier.semantics {liveRegion=LiveRegionMode.Polite},style=MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Text("Tap a date for details. Each saved day counts once.",style=MaterialTheme.typography.bodyMedium,color=palette.onSurfaceVariant)
            }
        }
    }
}

@Composable fun DemoDisclosure(title:String,content:@Composable ()->Unit) {
    var open by remember { mutableStateOf(false) }
    TextButton(onClick={open=!open}) { Text(if(open) "Close sample content" else "Preview "+title+" · Demo") }
    if(open) {
        Text("OFFLINE DEMO · FICTIONAL DATA",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
        content()
    }
}
