package app.stride

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

val LocalReducedMotion = staticCompositionLocalOf { false }
@Composable fun systemMotionDisabled(): Boolean {
    val owner = LocalLifecycleOwner.current
    var disabled by remember { mutableStateOf(!ValueAnimator.areAnimatorsEnabled()) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) disabled = !ValueAnimator.areAnimatorsEnabled()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    return disabled
}
@Composable fun revealProgress(key: Any): Float {
    val reduced = LocalReducedMotion.current
    val progress = remember(key, reduced) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(key, reduced) { if (!reduced) progress.animateTo(1f, tween(650, easing=FastOutSlowInEasing)) }
    return progress.value
}
@Composable fun NavGlyph(index: Int, selected: Boolean)=Glyph(index,if(selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
@Composable fun Glyph(index: Int, color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val w=size.width; val h=size.height; val stroke=Stroke(1.7.dp.toPx(),cap=StrokeCap.Round,join=StrokeJoin.Round)
        when(index) {
            0 -> { val p=Path().apply { moveTo(w*.12f,h*.45f);lineTo(w*.5f,h*.12f);lineTo(w*.88f,h*.45f);lineTo(w*.88f,h*.88f);lineTo(w*.61f,h*.88f);lineTo(w*.61f,h*.62f);lineTo(w*.39f,h*.62f);lineTo(w*.39f,h*.88f);lineTo(w*.12f,h*.88f);close() };drawPath(p,color,style=stroke) }
            1 -> { listOf(.52f,.23f,.37f).forEachIndexed { i,top -> drawLine(color,Offset(w*(.2f+i*.3f),h*top),Offset(w*(.2f+i*.3f),h*.85f),3.dp.toPx(),StrokeCap.Round) } }
            2 -> { drawCircle(color,w*.16f,Offset(w*.5f,h*.28f),style=stroke);drawArc(color,180f,180f,false,Offset(w*.2f,h*.55f),Size(w*.6f,h*.6f),style=stroke);drawCircle(color,w*.1f,Offset(w*.12f,h*.4f),style=stroke);drawCircle(color,w*.1f,Offset(w*.88f,h*.4f),style=stroke) }
            3 -> { val p=Path().apply { moveTo(w*.5f,h*.08f);lineTo(w*.88f,h*.42f);lineTo(w*.5f,h*.92f);lineTo(w*.12f,h*.42f);close() };drawPath(p,color,style=stroke);drawLine(color,Offset(w*.28f,h*.42f),Offset(w*.72f,h*.42f),1.5.dp.toPx()) }
            4 -> { drawCircle(color,w*.42f,center,style=stroke);drawCircle(color,w*.12f,Offset(w*.5f,h*.36f),style=stroke);drawArc(color,185f,170f,false,Offset(w*.25f,h*.58f),Size(w*.5f,h*.4f),style=stroke) }
            5 -> repeat(3) { i ->
                val y=h*(.21f+i*.29f)
                val x=w*(if(i==1) .65f else .35f)
                drawLine(color,Offset(.10f*w,y),Offset(x-.10f*w,y),1.7.dp.toPx())
                drawCircle(color,w*.09f,Offset(x,y),style=stroke)
                drawLine(color,Offset(x+.10f*w,y),Offset(.90f*w,y),1.7.dp.toPx())
            }
            6 -> {
                drawCircle(color,w*.38f,center,style=stroke)
                drawArc(color,90f,180f,true,Offset(w*.12f,h*.12f),Size(w*.76f,h*.76f))
            }
            7 -> repeat(3) { i ->
                val y=h*(.23f+.27f*i)
                drawCircle(color,2.dp.toPx(),Offset(w*.18f,y))
                drawLine(color,Offset(w*.37f,y),Offset(w*.88f,y),2.dp.toPx(),StrokeCap.Round)
            }
            8 -> {
                drawCircle(color,w*.39f,center,style=stroke)
                drawLine(color,center,Offset(w*.5f,h*.23f),2.dp.toPx())
                drawLine(color,center,Offset(w*.69f,h*.60f),2.dp.toPx())
            }
            9 -> {
                drawLine(color,Offset(.13f*w,.3f*h),Offset(.84f*w,.3f*h),2.dp.toPx(),StrokeCap.Round)
                drawLine(color,Offset(.13f*w,.7f*h),Offset(.6f*w,.7f*h),2.dp.toPx(),StrokeCap.Round)
                drawCircle(color,.1f*w,Offset(.84f*w,.3f*h))
                drawCircle(color,.1f*w,Offset(.6f*w,.7f*h))
            }
            10 -> {
                drawCircle(color,w*.28f,Offset(w*.43f,h*.43f),style=stroke)
                drawLine(color,Offset(w*.65f,h*.65f),Offset(w*.87f,h*.87f),1.9.dp.toPx(),StrokeCap.Round)
            }
            13 -> {
                drawCircle(color,w*.15f,Offset(w*.38f,h*.32f),style=stroke)
                drawArc(color,180f,180f,false,Offset(w*.1f,h*.58f),Size(w*.56f,h*.56f),style=stroke)
                drawLine(color,Offset(w*.8f,h*.24f),Offset(w*.8f,h*.54f),1.7.dp.toPx(),StrokeCap.Round)
                drawLine(color,Offset(w*.65f,h*.39f),Offset(w*.95f,h*.39f),1.7.dp.toPx(),StrokeCap.Round)
            }
            14 -> rotate(-40f) {
                drawRoundRect(color,Offset(w*.06f,h*.36f),Size(w*.88f,h*.28f),androidx.compose.ui.geometry.CornerRadius(h*.14f),style=stroke)
                drawLine(color,Offset(w*.33f,h*.36f),Offset(w*.33f,h*.64f),1.7.dp.toPx())
                drawLine(color,Offset(w*.67f,h*.36f),Offset(w*.67f,h*.64f),1.7.dp.toPx())
            }
            11,12 -> {
                val star=Path().apply {
                    repeat(10) { n ->
                        val r=w*(if(n%2==0) .42f else .19f)
                        val turn=-kotlin.math.PI/2+n*kotlin.math.PI/5
                        val at=Offset((w*.5f+r*kotlin.math.cos(turn)).toFloat(),(h*.53f+r*kotlin.math.sin(turn)).toFloat())
                        if(n==0) moveTo(at.x,at.y) else lineTo(at.x,at.y)
                    }
                    close()
                }
                drawPath(star,color,style=if(index==12) Fill else stroke)
            }
        }
    }
}
@Composable fun JourneyTrack(xp: Long, level: Int) {
    val start=app.stride.domain.Progression.threshold(level)
    val next=app.stride.domain.Progression.threshold(level+1)
    val fraction=((xp-start).toFloat()/(next-start)).coerceIn(0f,1f)
    val progress by animateFloatAsState(fraction,tween(if(LocalReducedMotion.current) 0 else 600),label="level progress")
    val accent=MaterialTheme.colorScheme.primary
    val track=MaterialTheme.colorScheme.onSurface.copy(alpha=.1f)
    Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Canvas(Modifier.fillMaxWidth().height(8.dp).semantics { contentDescription="$xp XP. Level $level. ${next-xp} XP until next level." }) {
            drawRoundRect(track,cornerRadius=androidx.compose.ui.geometry.CornerRadius(size.height/2))
            if(progress>0f) drawRoundRect(accent,size=Size(size.width*progress,size.height),cornerRadius=androidx.compose.ui.geometry.CornerRadius(size.height/2))
        }
        Text("${next-xp} XP to level ${level+1} · offline demo",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
