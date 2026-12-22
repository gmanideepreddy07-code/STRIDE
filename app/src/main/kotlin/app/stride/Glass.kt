package app.stride

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import app.stride.design.LocalStrideColors

// No backdrop capture, offscreen blur or continuous animation. Keep the rim outside the ink.
internal fun Modifier.glassFace(shape:RoundedCornerShape,fill:Brush,dark:Boolean=true):Modifier {
    val edge=if(dark) Color.White else Color(0xFF315578)
    val rim=Brush.linearGradient(listOf(edge.copy(if(dark) .28f else .17f),edge.copy(.045f),edge.copy(.15f)))
    return clip(shape).background(fill).border(1.dp,rim,shape)
}

@Composable internal fun Modifier.panel(radius:Int,outer:Boolean=false):Modifier {
    val dark=LocalStrideColors.current.dark
    val fill=remember(dark,outer) {
        Brush.linearGradient(when {
            outer && dark -> listOf(Color(0xF324232C),Color(0xF5121219),Color(0xF51A1822))
            outer -> listOf(Color(0xF8FFFFFF),Color(0xF0EEEDF4))
            dark -> listOf(Color(0xFF28272F),Color(0xFF1E1D24))
            else -> listOf(Color.White,Color(0xFFFEFDFF))
        })
    }
    return if(outer) glassFace(RoundedCornerShape(radius.dp),fill,dark)
        else clip(RoundedCornerShape(radius.dp)).background(fill)
}

// A single selection lens moves behind equal-width targets. Labels never rely on the lens for contrast.
@Composable internal fun Modifier.selectionLens(index:Int,count:Int):Modifier {
    val reduced=LocalReducedMotion.current
    val position=animateFloatAsState(index.coerceAtLeast(0).toFloat(),if(reduced) snap() else tween(230,easing=FastOutSlowInEasing),label="Selection")
    return drawWithCache {
        val width=size.width/count.coerceAtLeast(1)
        val radius=CornerRadius(size.height/2)
        val fill=Brush.verticalGradient(listOf(Color(0xFF494452),Color(0xFF32313A)))
        val rim=Brush.verticalGradient(listOf(Color(0x99F6FFEA),Color(0x28EDF7C9)))
        onDrawBehind {
            if(index>=0) {
                val left=width*(if(layoutDirection==LayoutDirection.Rtl) count-1-position.value else position.value)
                drawRoundRect(rim,Offset(left,0f),Size(width,size.height),radius)
                val stroke=1.dp.toPx()
                if(width>2*stroke && size.height>2*stroke)
                    drawRoundRect(fill,Offset(left+stroke,stroke),Size(width-2*stroke,size.height-2*stroke),radius)
            }
        }
    }
}

/** A decorative frequency pattern, isolated from measurement plots and screen readers. */
@Composable internal fun SignalBanner(title:String,caption:String,modifier:Modifier=Modifier) {
    val big=androidx.compose.ui.platform.LocalDensity.current.fontScale>1.15f || title.length>16 || caption.length>18
    val brush=remember { Brush.linearGradient(listOf(Color(0xFF672A69),Color(0xFFB9144F),Color(0xFFAD3247))) }
    Box(modifier.fillMaxWidth().glassFace(RoundedCornerShape(28.dp),brush).padding(20.dp)) {
        if(!big) Canvas(Modifier.matchParentSize()) {
            val cell=minOf(size.width/38f,size.height/10f)
            repeat(10) { i ->
                val rows=listOf(2,4,6,8,5,3,5,9,7,4)[i]
                repeat(rows) { j ->
                    drawCircle(Color.White.copy(.35f+j*.055f),cell*.31f,Offset(size.width-cell*(i+.5f),size.height/2+(j-(rows-1)/2f)*cell))
                }
            }
        }
        Column(Modifier.fillMaxWidth(if(big) 1f else .71f),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(caption,color=Color.White,style=MaterialTheme.typography.labelLarge)
            Text(title,Modifier.semantics { heading() },color=Color.White,
                style=if(title.length<=14 && title.all { it.isLetter() || it==' ' }) matrixHeading(MaterialTheme.typography.headlineMedium)
                    else MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable internal fun SurfaceLabel(text:String) {
    Text(text,Modifier.padding(top=10.dp,bottom=4.dp).semantics { heading() },
        style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.onSurface)
}
