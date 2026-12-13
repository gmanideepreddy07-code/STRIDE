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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.semantics.*

@Composable fun SportPhoto(track:Boolean,modifier:Modifier) {
    Image(painterResource(if(track) R.drawable.track else R.drawable.sprint),null,
        modifier=modifier,contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
}

@Composable fun CoverTitle(text:String,modifier:Modifier=Modifier,size:Int=38) {
    Text(text,modifier,color=Color.White,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,
        fontSize=size.sp,lineHeight=size.sp,letterSpacing=(-1.5).sp)
}

@Composable fun PhotoHeader(title:String,track:Boolean=true,tall:Boolean=false) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color.Black)) {
        SportPhoto(track,Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent,Color.Black.copy(.84f)))))
        Column(Modifier.heightIn(min=if(tall) 242.dp else 154.dp).padding(20.dp),verticalArrangement=Arrangement.Bottom) {
            CoverTitle(title)
        }
    }
}

@Composable fun PulseArt() {
    val t=revealProgress("pulse")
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
            drawPath(path,lerp(color,Color(0xFFFFC18C),n/44f).copy(alpha=.72f),style=Stroke(.75.dp.toPx()))
        }
    }
}

@Composable fun Wordmark() {
    val accent=MaterialTheme.colorScheme.primary
    Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically) {
        Canvas(Modifier.size(26.dp,21.dp)) {
            repeat(3) { i ->
                val x=size.width*i*.28f
                drawLine(accent.copy(alpha=1f-i*.22f),Offset(x,size.height*.9f),Offset(x+size.width*.35f,size.height*(.4f-i*.16f)),4.dp.toPx())
            }
        }
        Text("STRIDE",Modifier.padding(start=9.dp),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Black,fontStyle=FontStyle.Italic,letterSpacing=1.sp)
    }
}

@Composable fun ActionTile(index:Int,title:String,description:String,click:()->Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick=click).padding(horizontal=14.dp,vertical=16.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(15.dp)) {
        NavGlyph(index,true)
        Column(Modifier.weight(1f)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            if(description.isNotBlank()) Text(description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("›",fontSize=24.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable fun Fold(title:String,content:@Composable ()->Unit) {
    var expanded by rememberSaveable(title) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color=MaterialTheme.colorScheme.onSurface.copy(.12f))
        Row(Modifier.fillMaxWidth().semantics { stateDescription=if(expanded) "Expanded" else "Collapsed" }.clickable { expanded=!expanded }.heightIn(min=48.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
            Text(if(expanded) "−" else "+",fontSize=22.sp,color=MaterialTheme.colorScheme.primary)
        }
        if(expanded) content()
    }
}

@Composable fun Dashboard(health:()->Unit) {
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val preview=LocalInspectionMode.current
    var xp by remember { mutableStateOf<PersonalXp?>(null) }
    var failed by remember { mutableStateOf(false) }
    if(!preview) {
        LaunchedEffect(lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    xp=PrivateHealthStore(context).progress()
                    failed=false
                    kotlinx.coroutines.awaitCancellation()
                } catch(e:kotlinx.coroutines.CancellationException) { throw e }
                catch(e:Exception) { failed=true }
                finally { xp=null }
            }
        }
    }
    val value=xp
    val palette=MaterialTheme.colorScheme
    val date=if(preview) LocalDate.of(2026,12,13) else LocalDate.now()
    val visible=value ?: PersonalXp()
    val next=Progression.threshold(visible.level+1)
    val start=Progression.threshold(visible.level)
    val progress=revealProgress(visible.total)
    val compact=androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height < with(androidx.compose.ui.platform.LocalDensity.current){760.dp.toPx()}
    Box(Modifier.fillMaxWidth().background(Color.Black)) {
        SportPhoto(false,Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(0f to Color.Black.copy(.55f),.27f to Color.Transparent,.50f to Color.Transparent,.86f to Color.Black.copy(.83f),1f to palette.background)))
        Column(Modifier.fillMaxWidth().padding(horizontal=22.dp)) {
            Row(Modifier.fillMaxWidth().padding(top=16.dp),verticalAlignment=Alignment.CenterVertically) {
                CompositionLocalProvider(LocalContentColor provides Color.White) { Box(Modifier.weight(1f)) { Wordmark() } }
                Text(date.format(DateTimeFormatter.ofPattern("EEE  dd MMM")).uppercase(),color=Color.White,style=MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(if(compact) 144.dp else 196.dp))
            Text("LEVEL "+visible.level.toString().padStart(2,'0')+"   /   "+Progression.rank(visible.level).uppercase(),
                style=MaterialTheme.typography.labelSmall,color=Color.White)
            Row(verticalAlignment=Alignment.Bottom) {
                CoverTitle(if(failed) "—" else visible.total.toString(),size=if(visible.total<10000L) 68 else 44)
                CoverTitle("XP",Modifier.padding(start=8.dp,bottom=7.dp),26)
            }
        }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal=22.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            LinearProgressIndicator(progress={progress*(visible.total-start)/(next-start)},modifier=Modifier.fillMaxWidth().height(6.dp),trackColor=palette.onSurface.copy(.17f))
            Text(if(failed) "Open Health to check saved progress" else (next-visible.total).toString()+" XP to level "+(visible.level+1),style=MaterialTheme.typography.bodyMedium,color=palette.onSurfaceVariant)
        }
        Surface(shape=RoundedCornerShape(22.dp),color=palette.surface) {
            Column(Modifier.fillMaxWidth().padding(17.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Text("Last 7 days",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
                    val count=(6 downTo 0).count { date.minusDays(it.toLong()) in visible.dates }
                    Text(if(value==null) "PRIVATE XP" else "+"+(count*PersonalXp.DAILY)+" XP",style=MaterialTheme.typography.labelSmall,color=palette.primary)
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                    for(i in 6 downTo 0) {
                        val day=date.minusDays(i.toLong())
                        val earned=day in visible.dates
                        Column(Modifier.weight(1f).semantics(mergeDescendants=true) {contentDescription=day.toString()+if(earned) " XP earned" else " No saved XP"},horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            Text(day.format(DateTimeFormatter.ofPattern("EEE")),style=MaterialTheme.typography.labelSmall,color=palette.onSurfaceVariant)
                            Box(Modifier.size(32.dp).background(if(earned) palette.primary else if(i==0) palette.onSurface else palette.onSurface.copy(.065f),RoundedCornerShape(50)),contentAlignment=Alignment.Center) {
                                Text(day.dayOfMonth.toString(),fontSize=13.sp,fontWeight=FontWeight.Bold,color=if(earned) palette.onPrimary else if(i==0) palette.surface else palette.onSurface)
                            }
                            Box(Modifier.size(4.dp).background(if(earned) palette.primary else Color.Transparent,RoundedCornerShape(50)))
                        }
                    }
                }
            }
        }
        Button(onClick=health,modifier=Modifier.fillMaxWidth().heightIn(min=56.dp),shape=RoundedCornerShape(18.dp)) {
            Text(if(value==null) "Import steps & sleep" else "Update progress",fontWeight=FontWeight.Bold,fontSize=16.sp)
            Spacer(Modifier.weight(1f))
            Text("↗",fontSize=22.sp)
        }
        Text(if(value==null) "Earn 50 XP per recorded day. Save private XP in Health to see it here." else "Your saved private XP stays on this phone.",style=MaterialTheme.typography.bodySmall,color=palette.onSurfaceVariant)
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
